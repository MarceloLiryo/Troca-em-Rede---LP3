import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

import { Usuario, UsuarioEntrada, UsuarioResumo } from '../models/usuario';

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/usuarios';

  listar() {
    return this.http.get<UsuarioResumo[]>(this.api);
  }

  buscar(id: number) {
    return this.http.get<Usuario>(`${this.api}/${id}`);
  }

  criar(dados: UsuarioEntrada, senha: string) {
    return this.http.post<Usuario>(this.api, { dados, senha });
  }

  atualizar(id: number, dados: UsuarioEntrada) {
    return this.http.put<Usuario>(`${this.api}/${id}`, dados);
  }

  excluir(id: number) {
    return this.http.delete<void>(`${this.api}/${id}`);
  }
}
