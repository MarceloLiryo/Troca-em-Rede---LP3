import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { catchError, EMPTY, finalize, of, switchMap } from 'rxjs';

import { mensagemErroDaApi } from '../../../shared/http/mensagem-erro';
import { SessaoService } from '../../../sessao/services/sessao-service';
import { UsuarioService } from '../../services/usuario-service';

@Component({
  selector: 'app-usuario-form',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
  ],
  templateUrl: './usuario-form.html',
  styleUrl: './usuario-form.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UsuarioForm {
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly service = inject(UsuarioService);
  protected readonly sessao = inject(SessaoService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly destroyRef = inject(DestroyRef);
  private id: number | null = null;

  protected readonly editando = signal(false);
  protected readonly carregando = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erroCarga = signal('');
  protected readonly erroSalvar = signal('');

  protected readonly form = this.formBuilder.group({
    nome: ['', [Validators.required, Validators.maxLength(100), Validators.pattern(/\S/)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
    cidade: ['', [Validators.required, Validators.maxLength(100), Validators.pattern(/\S/)]],
    telefone: [
      '',
      [
        Validators.required,
        Validators.maxLength(30),
        Validators.pattern(/^[+()0-9 .-]*[0-9][+()0-9 .-]*$/),
      ],
    ],
  });

  protected readonly senha = this.formBuilder.control('', [
    Validators.required,
    Validators.minLength(8),
    Validators.maxLength(100),
    Validators.pattern(/\S/),
  ]);

  constructor() {
    this.route.paramMap
      .pipe(
        switchMap((params) => {
          const parametro = params.get('id');
          this.editando.set(parametro !== null);
          this.carregando.set(false);
          this.erroCarga.set('');
          this.erroSalvar.set('');
          this.form.reset();
          this.senha.reset();
          this.id = null;

          if (parametro === null) {
            return of(null);
          }

          const id = Number(parametro);
          if (!/^\d+$/.test(parametro) || !Number.isSafeInteger(id) || id <= 0) {
            this.erroCarga.set('O ID do usuário deve ser um número positivo.');
            return EMPTY;
          }

          this.id = id;
          this.carregando.set(true);
          return this.service.buscar(id).pipe(
            catchError((erro: unknown) => {
              this.erroCarga.set(mensagemErroDaApi(erro, 'Não foi possível carregar o usuário.'));
              return EMPTY;
            }),
            finalize(() => this.carregando.set(false)),
          );
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((usuario) => {
        if (usuario) {
          this.form.reset(usuario);
        }
      });
  }

  protected salvar(): void {
    if (this.form.invalid || this.salvando() || this.carregando() || this.erroCarga()) {
      return;
    }

    const { nome, email, cidade, telefone } = this.form.getRawValue();
    const dados = {
      nome: nome.trim(),
      email: email.trim(),
      cidade: cidade.trim(),
      telefone: telefone.trim(),
    };
    const id = this.id;
    if (id === null && this.senha.invalid) {
      return;
    }
    const requisicao =
      id === null
        ? this.sessao.carregar().pipe(switchMap(() => this.service.criar(dados, this.senha.value)))
        : this.service.atualizar(id, dados);

    this.erroSalvar.set('');
    this.salvando.set(true);
    requisicao
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.salvando.set(false)),
      )
      .subscribe({
        next: () => {
          this.snackBar.open(
            id === null ? 'Usuário cadastrado.' : 'Usuário atualizado.',
            'Fechar',
            { duration: 4000 },
          );
          void this.router.navigate([this.sessao.conta() ? '/usuarios' : '/entrar']);
        },
        error: (erro: unknown) =>
          this.erroSalvar.set(mensagemErroDaApi(erro, 'Não foi possível salvar o usuário.')),
      });
  }
}
