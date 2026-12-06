import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { RouterLink } from '@angular/router';
import { filter, finalize, switchMap, tap } from 'rxjs';

import { Confirmacao, DadosConfirmacao } from '../../../shared/components/confirmacao/confirmacao';
import { mensagemErroDaApi } from '../../../shared/http/mensagem-erro';
import { ItensLista } from '../../components/itens-lista/itens-lista';
import { Item } from '../../models/item';
import { ItemService } from '../../services/item-service';

@Component({
  selector: 'app-meus-itens',
  imports: [
    RouterLink,
    MatButtonModule,
    MatDialogModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
    ItensLista,
  ],
  templateUrl: './meus-itens.html',
  styleUrl: './meus-itens.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MeusItens {
  private readonly service = inject(ItemService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly itens = signal<Item[]>([]);
  protected readonly carregando = signal(false);
  protected readonly excluindo = signal(false);
  protected readonly erroLista = signal('');
  protected readonly erroExclusao = signal('');

  constructor() {
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.erroLista.set('');
    this.service
      .listar()
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.carregando.set(false)),
      )
      .subscribe({
        next: (itens) => this.itens.set(itens),
        error: (erro: unknown) =>
          this.erroLista.set(mensagemErroDaApi(erro, 'Não foi possível carregar os anúncios.')),
      });
  }

  protected confirmarExclusao(item: Item): void {
    this.erroExclusao.set('');
    this.dialog
      .open<Confirmacao, DadosConfirmacao, boolean>(Confirmacao, {
        data: {
          titulo: 'Excluir anúncio?',
          mensagem: `Você deseja excluir “${item.titulo}”?`,
          acao: 'Excluir anúncio',
        },
        width: '26rem',
      })
      .afterClosed()
      .pipe(
        filter((confirmado) => confirmado === true),
        tap(() => this.excluindo.set(true)),
        switchMap(() => this.service.excluir(item.id)),
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.excluindo.set(false)),
      )
      .subscribe({
        next: () => {
          this.snackBar.open('Anúncio excluído.', 'Fechar', { duration: 4000 });
          this.carregar();
        },
        error: (erro: unknown) =>
          this.erroExclusao.set(mensagemErroDaApi(erro, 'Não foi possível excluir o anúncio.')),
      });
  }
}
