import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { MatCardModule } from '@angular/material/card';

import { PropostaHistorico, StatusProposta } from '../../services/proposta-service';

@Component({
  selector: 'app-propostas-lista',
  imports: [DatePipe, MatCardModule],
  templateUrl: './propostas-lista.html',
  styleUrl: './propostas-lista.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PropostasLista {
  readonly propostas = input.required<PropostaHistorico[]>();
  readonly tipo = input.required<'enviadas' | 'recebidas'>();

  protected readonly rotulos: Record<StatusProposta, string> = {
    PENDENTE: 'Pendente',
  };
}
