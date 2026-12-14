import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

export interface PropostaEntrada {
  itemDesejadoId: number;
  itensOfertadosIds: number[];
  mensagem: string | null;
}

export type StatusProposta =
  'PENDENTE' | 'ACEITA' | 'RECUSADA' | 'CANCELADA' | 'CONCLUIDA' | 'DESATUALIZADA';
export type AcaoProposta = 'aceite' | 'recusa' | 'cancelamento' | 'conclusao';

export interface Proposta extends PropostaEntrada {
  id: number;
  status: StatusProposta;
  criadaEm: string;
}

interface AnuncioDaProposta {
  id: number;
  titulo: string;
}

export interface PropostaHistorico {
  id: number;
  outraPessoa: string;
  itemDesejado: AnuncioDaProposta;
  itensOfertados: AnuncioDaProposta[];
  mensagem: string | null;
  status: StatusProposta;
  criadaEm: string;
}

export interface HistoricoPropostasDTO {
  enviadas: PropostaHistorico[];
  recebidas: PropostaHistorico[];
}

export interface MensagemProposta {
  id: number;
  propostaId: number;
  autorId: number;
  autorNome: string;
  conteudo: string;
  enviadaEm: string;
}

@Injectable({ providedIn: 'root' })
export class PropostaService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/propostas';

  criar(dados: PropostaEntrada) {
    return this.http.post<Proposta>(this.api, dados);
  }

  listar() {
    return this.http.get<HistoricoPropostasDTO>(this.api);
  }

  responder(id: number, acao: AcaoProposta) {
    return this.http.post<void>(`${this.api}/${id}/${acao}`, null);
  }

  listarMensagens(propostaId: number) {
    return this.http.get<MensagemProposta[]>(`${this.api}/${propostaId}/mensagens`);
  }

  enviarMensagem(propostaId: number, conteudo: string) {
    return this.http.post<MensagemProposta>(`${this.api}/${propostaId}/mensagens`, { conteudo });
  }
}
