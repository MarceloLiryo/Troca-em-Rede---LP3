import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { mensagemErroDaApi } from '../../../shared/http/mensagem-erro';
import { DesejosLista } from '../../components/desejos-lista/desejos-lista';
import { ItemDesejo } from '../../models/desejo';
import { DesejoService } from '../../services/desejo-service';

@Component({
  selector: 'app-lista-desejos',
  imports: [
    RouterLink,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
    DesejosLista,
  ],
  templateUrl: './lista-desejos.html',
  styleUrl: './lista-desejos.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ListaDesejos {
  private readonly service = inject(DesejoService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly desejos = signal<ItemDesejo[]>([]);
  protected readonly carregando = signal(false);
  protected readonly removendo = signal(false);
  protected readonly erro = signal('');

  constructor() {
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.erro.set('');
    this.service
      .listar()
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.carregando.set(false)),
      )
      .subscribe({
        next: (lista) => this.desejos.set(lista),
        error: (erro: unknown) =>
          this.erro.set(mensagemErroDaApi(erro, 'Não foi possível carregar sua lista de desejos.')),
      });
  }

  protected remover(desejo: ItemDesejo): void {
    this.removendo.set(true);
    this.service
      .remover(desejo.itemId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.removendo.set(false)),
      )
      .subscribe({
        next: () => {
          this.desejos.update((atual) => atual.filter((item) => item.itemId !== desejo.itemId));
          this.snackBar.open('Anúncio removido dos favoritos.', 'Fechar', { duration: 3500 });
        },
        error: (erro: unknown) =>
          this.snackBar.open(
            mensagemErroDaApi(erro, 'Não foi possível remover o anúncio dos favoritos.'),
            'Fechar',
            { duration: 4000 },
          ),
      });
  }
}
