import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

export interface PropostaEntrada {
  itemDesejadoId: number;
  itensOfertadosIds: number[];
  mensagem: string | null;
}

export interface Proposta extends PropostaEntrada {
  id: number;
  status: 'PENDENTE';
  criadaEm: string;
}

@Injectable({ providedIn: 'root' })
export class PropostaService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/propostas';

  criar(dados: PropostaEntrada) {
    return this.http.post<Proposta>(this.api, dados);
  }
}
