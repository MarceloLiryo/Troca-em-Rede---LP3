import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTabsModule } from '@angular/material/tabs';
import { finalize } from 'rxjs';

import { mensagemErroDaApi } from '../../../shared/http/mensagem-erro';
import { PropostasLista } from '../../components/propostas-lista/propostas-lista';
import { HistoricoPropostasDTO, PropostaService } from '../../services/proposta-service';

@Component({
  selector: 'app-historico-propostas',
  imports: [MatButtonModule, MatProgressSpinnerModule, MatTabsModule, PropostasLista],
  templateUrl: './historico-propostas.html',
  styleUrl: './historico-propostas.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class HistoricoPropostas {
  private readonly propostas = inject(PropostaService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly historico = signal<HistoricoPropostasDTO | null>(null);
  protected readonly carregando = signal(false);
  protected readonly erro = signal('');

  constructor() {
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.erro.set('');

    this.propostas
      .listar()
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.carregando.set(false)),
      )
      .subscribe({
        next: (historico) => this.historico.set(historico),
        error: (erro: unknown) =>
          this.erro.set(mensagemErroDaApi(erro, 'Não foi possível carregar as propostas.')),
      });
  }
}
