import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { catchError, EMPTY, finalize, forkJoin, switchMap } from 'rxjs';

import { CatalogoService } from '../../../catalogo/services/catalogo-service';
import { estadosConservacao, Item } from '../../../itens/models/item';
import { ItemService } from '../../../itens/services/item-service';
import { mensagemErroDaApi } from '../../../shared/http/mensagem-erro';
import { PropostaService } from '../../services/proposta-service';

@Component({
  selector: 'app-nova-proposta',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatCheckboxModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './nova-proposta.html',
  styleUrl: './nova-proposta.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class NovaProposta {
  private readonly route = inject(ActivatedRoute);
  private readonly catalogo = inject(CatalogoService);
  private readonly itens = inject(ItemService);
  private readonly propostas = inject(PropostaService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly desejado = signal<Item | null>(null);
  protected readonly disponiveis = signal<Item[]>([]);
  protected readonly carregando = signal(false);
  protected readonly enviando = signal(false);
  protected readonly enviada = signal(false);
  protected readonly erroCarga = signal('');
  protected readonly erroEnvio = signal('');
  protected readonly estadosConservacao = estadosConservacao;

  protected readonly form = this.formBuilder.group({
    itensOfertadosIds: this.formBuilder.control<number[]>([], Validators.required),
    mensagem: ['', Validators.maxLength(500)],
  });

  constructor() {
    this.route.paramMap
      .pipe(
        switchMap((params) => {
          const id = Number(params.get('id'));
          this.desejado.set(null);
          this.enviada.set(false);
          this.erroCarga.set('');
          this.erroEnvio.set('');
          this.form.reset();

          if (!Number.isSafeInteger(id) || id <= 0) {
            this.erroCarga.set('O ID do anúncio deve ser um número positivo.');
            return EMPTY;
          }

          this.carregando.set(true);
          return forkJoin({
            desejado: this.catalogo.buscarParaTroca(id),
            meusItens: this.itens.listar(),
          }).pipe(
            catchError((erro: unknown) => {
              this.erroCarga.set(mensagemErroDaApi(erro, 'Não foi possível carregar os anúncios.'));
              return EMPTY;
            }),
            finalize(() => this.carregando.set(false)),
          );
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe(({ desejado, meusItens }) => {
        this.desejado.set(desejado);
        this.disponiveis.set(meusItens.filter((item) => item.status === 'DISPONIVEL'));
      });
  }

  protected alternarItem(id: number, selecionado: boolean): void {
    const controle = this.form.controls.itensOfertadosIds;
    const ids = controle.value;
    controle.setValue(selecionado ? [...ids, id] : ids.filter((itemId) => itemId !== id));
  }

  protected enviar(): void {
    const desejado = this.desejado();
    if (!desejado || this.form.invalid || this.enviando() || this.enviada()) {
      return;
    }

    const { itensOfertadosIds, mensagem } = this.form.getRawValue();
    this.erroEnvio.set('');
    this.enviando.set(true);
    this.propostas
      .criar({
        itemDesejadoId: desejado.id,
        itensOfertadosIds,
        mensagem: mensagem.trim() || null,
      })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.enviando.set(false)),
      )
      .subscribe({
        next: () => this.enviada.set(true),
        error: (erro: unknown) => {
          this.erroEnvio.set(mensagemErroDaApi(erro, 'Não foi possível enviar a proposta.'));
        },
      });
  }
}
