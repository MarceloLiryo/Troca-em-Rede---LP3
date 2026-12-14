import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

import { Avaliacao, AvaliacaoEntrada, ResumoAvaliacoes } from '../models/avaliacao';

@Injectable({ providedIn: 'root' })
export class AvaliacaoService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api';

  criar(propostaId: number, dados: AvaliacaoEntrada) {
    return this.http.post<Avaliacao>(`${this.api}/propostas/${propostaId}/avaliacoes`, dados);
  }

  listarPorProposta(propostaId: number) {
    return this.http.get<Avaliacao[]>(`${this.api}/propostas/${propostaId}/avaliacoes`);
  }

  resumirPorUsuario(usuarioId: number) {
    return this.http.get<ResumoAvaliacoes>(`${this.api}/usuarios/${usuarioId}/avaliacoes`);
  }
}
