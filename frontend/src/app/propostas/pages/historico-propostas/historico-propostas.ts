import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTabsModule } from '@angular/material/tabs';
import { finalize } from 'rxjs';

import {
  AvaliacaoDialog,
  DadosAvaliacaoDialog,
} from '../../../avaliacoes/components/avaliacao-dialog/avaliacao-dialog';
import { Confirmacao, DadosConfirmacao } from '../../../shared/components/confirmacao/confirmacao';
import { mensagemErroDaApi } from '../../../shared/http/mensagem-erro';
import {
  DadosMensagensDialog,
  MensagensDialog,
} from '../../components/mensagens-dialog/mensagens-dialog';
import { PropostasLista } from '../../components/propostas-lista/propostas-lista';
import {
  AcaoProposta,
  HistoricoPropostasDTO,
  PropostaHistorico,
  PropostaService,
} from '../../services/proposta-service';

@Component({
  selector: 'app-historico-propostas',
  imports: [
    MatButtonModule,
    MatDialogModule,
    MatProgressSpinnerModule,
    MatTabsModule,
    PropostasLista,
  ],
  templateUrl: './historico-propostas.html',
  styleUrl: './historico-propostas.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class HistoricoPropostas {
  private readonly propostas = inject(PropostaService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly dialog = inject(MatDialog);

  protected readonly historico = signal<HistoricoPropostasDTO | null>(null);
  protected readonly carregando = signal(false);
  protected readonly erro = signal('');
  protected readonly respondendo = signal(false);
  protected readonly aviso = signal('');

  protected abrirMensagens(proposta: PropostaHistorico): void {
    this.dialog.open<MensagensDialog, DadosMensagensDialog>(MensagensDialog, {
      data: {
        propostaId: proposta.id,
        itemTitulo: proposta.itemDesejado.titulo,
        outraPessoa: proposta.outraPessoa,
        status: proposta.status,
      },
      width: '32rem',
    });
  }

  protected abrirAvaliacao(proposta: PropostaHistorico): void {
    this.dialog
      .open<AvaliacaoDialog, DadosAvaliacaoDialog, boolean>(AvaliacaoDialog, {
        data: {
          propostaId: proposta.id,
          outraPessoa: proposta.outraPessoa,
          itemTitulo: proposta.itemDesejado.titulo,
        },
        width: '30rem',
      })
      .afterClosed()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((salvou) => {
        if (salvou) {
          this.aviso.set('Avaliação registrada com sucesso.');
        }
      });
  }

  protected decidir({ proposta, acao }: { proposta: PropostaHistorico; acao: AcaoProposta }): void {
    if (acao === 'aceite' || acao === 'conclusao') {
      this.dialog
        .open<Confirmacao, DadosConfirmacao, boolean>(Confirmacao, {
          data:
            acao === 'conclusao'
              ? {
                  titulo: 'Concluir a troca?',
                  mensagem: `Confirme que a troca de “${proposta.itemDesejado.titulo}” pelos itens ofertados já aconteceu. Todos esses anúncios serão marcados como trocados.`,
                  acao: 'Concluir troca',
                }
              : {
                  titulo: 'Aceitar a proposta?',
                  mensagem: `“${proposta.itemDesejado.titulo}” e os itens ofertados ficarão reservados. As outras propostas pendentes que usam algum desses itens serão recusadas.`,
                  acao: 'Aceitar proposta',
                },
          width: '28rem',
        })
        .afterClosed()
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe((confirmado) => {
          if (confirmado) this.responder(proposta.id, acao);
        });
    } else {
      this.responder(proposta.id, acao);
    }
  }

  private responder(id: number, acao: AcaoProposta): void {
    this.respondendo.set(true);
    this.aviso.set('');
    this.propostas
      .responder(id, acao)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.respondendo.set(false)),
      )
      .subscribe({
        next: () => {
          const mensagens = {
            aceite: 'Proposta aceita. Os itens estão reservados.',
            recusa: 'Proposta recusada.',
            cancelamento: 'Proposta cancelada.',
            conclusao: 'Troca concluída. Os itens foram marcados como trocados.',
          };
          this.aviso.set(mensagens[acao]);
          this.carregar();
        },
        error: (erro: unknown) => {
          this.aviso.set(mensagemErroDaApi(erro, 'Não foi possível registrar a decisão.'));
          this.carregar();
        },
      });
  }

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
