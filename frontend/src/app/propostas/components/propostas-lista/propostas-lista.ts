import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';

import { AcaoProposta, PropostaHistorico, StatusProposta } from '../../services/proposta-service';

@Component({
  selector: 'app-propostas-lista',
  imports: [DatePipe, MatButtonModule, MatCardModule],
  templateUrl: './propostas-lista.html',
  styleUrl: './propostas-lista.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PropostasLista {
  readonly propostas = input.required<PropostaHistorico[]>();
  readonly tipo = input.required<'enviadas' | 'recebidas'>();
  readonly ocupado = input.required<boolean>();
  readonly decidir = output<{ proposta: PropostaHistorico; acao: AcaoProposta }>();
  readonly abrirMensagens = output<PropostaHistorico>();
  readonly abrirAvaliacao = output<PropostaHistorico>();

  protected readonly rotulos: Record<StatusProposta, string> = {
    PENDENTE: 'Pendente',
    ACEITA: 'Aceita',
    RECUSADA: 'Recusada',
    CANCELADA: 'Cancelada',
    CONCLUIDA: 'Concluída',
    DESATUALIZADA: 'Desatualizada',
  };
}
