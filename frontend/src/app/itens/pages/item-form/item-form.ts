import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { catchError, EMPTY, finalize, forkJoin, of, switchMap } from 'rxjs';

import { Categoria } from '../../../categorias/models/categoria';
import { CategoriaService } from '../../../categorias/services/categoria-service';
import { mensagemErroDaApi } from '../../../shared/http/mensagem-erro';
import { EstadoConservacao, estadosConservacao, ItemEntrada } from '../../models/item';
import { ItemService } from '../../services/item-service';

@Component({
  selector: 'app-item-form',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
  ],
  templateUrl: './item-form.html',
  styleUrl: './item-form.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ItemForm {
  private readonly formBuilder = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly itens = inject(ItemService);
  private readonly categoriasService = inject(CategoriaService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly destroyRef = inject(DestroyRef);
  private id: number | null = null;

  protected readonly editando = signal(false);
  protected readonly carregando = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erroCarga = signal('');
  protected readonly erroSalvar = signal('');
  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly estados = Object.entries(estadosConservacao);

  protected readonly form = this.formBuilder.group({
    titulo: this.formBuilder.nonNullable.control('', [
      Validators.required,
      Validators.maxLength(120),
      Validators.pattern(/\S/),
    ]),
    descricao: this.formBuilder.nonNullable.control('', [
      Validators.required,
      Validators.maxLength(1000),
      Validators.pattern(/\S/),
    ]),
    categoriaId: this.formBuilder.control<number | null>(null, Validators.required),
    estadoConservacao: this.formBuilder.control<EstadoConservacao | null>(
      null,
      Validators.required,
    ),
    fotoUrl: this.formBuilder.nonNullable.control('', [
      Validators.maxLength(2048),
      Validators.pattern(/^(?:https?:\/\/[^/\s]+.*|\/imagens\/anuncios\/[a-z0-9-]+\.jpg)$/i),
    ]),
  });

  constructor() {
    this.route.paramMap
      .pipe(
        switchMap((params) => {
          const parametro = params.get('id');
          this.editando.set(parametro !== null);
          this.erroCarga.set('');
          this.erroSalvar.set('');
          this.form.reset();

          const id = parametro === null ? null : Number(parametro);
          if (
            id !== null &&
            (!/^\d+$/.test(parametro ?? '') || !Number.isSafeInteger(id) || id <= 0)
          ) {
            this.erroCarga.set('O ID do anúncio deve ser um número positivo.');
            return EMPTY;
          }

          this.id = id;
          this.carregando.set(true);
          return forkJoin({
            categorias: this.categoriasService.listar(),
            item: id === null ? of(null) : this.itens.buscar(id),
          }).pipe(
            catchError((erro: unknown) => {
              this.erroCarga.set(
                mensagemErroDaApi(erro, 'Não foi possível carregar o formulário.'),
              );
              return EMPTY;
            }),
            finalize(() => this.carregando.set(false)),
          );
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe(({ categorias, item }) => {
        this.categorias.set(categorias);
        if (item?.status === 'DISPONIVEL') {
          this.form.reset({ ...item, fotoUrl: item.fotoUrl ?? '' });
        } else if (item) {
          this.erroCarga.set('Anúncios reservados ou trocados não podem ser editados.');
        }
      });
  }

  protected salvar(): void {
    if (this.form.invalid || this.salvando() || this.carregando() || this.erroCarga()) {
      return;
    }

    const { titulo, descricao, categoriaId, estadoConservacao, fotoUrl } = this.form.getRawValue();
    if (categoriaId === null || estadoConservacao === null) {
      return;
    }

    const dados: ItemEntrada = {
      titulo: titulo.trim(),
      descricao: descricao.trim(),
      categoriaId,
      estadoConservacao,
      fotoUrl: fotoUrl.trim() || null,
    };
    const id = this.id;
    const requisicao = id === null ? this.itens.criar(dados) : this.itens.atualizar(id, dados);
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
            id === null ? 'Anúncio cadastrado.' : 'Anúncio atualizado.',
            'Fechar',
            {
              duration: 4000,
            },
          );
          void this.router.navigate(['/itens']);
        },
        error: (erro: unknown) =>
          this.erroSalvar.set(mensagemErroDaApi(erro, 'Não foi possível salvar o anúncio.')),
      });
  }
}
