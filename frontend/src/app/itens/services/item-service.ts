import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

import { Item, ItemEntrada } from '../models/item';

@Injectable({ providedIn: 'root' })
export class ItemService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/itens';

  listar() {
    return this.http.get<Item[]>(this.api);
  }

  buscar(id: number) {
    return this.http.get<Item>(`${this.api}/${id}`);
  }

  criar(dados: ItemEntrada) {
    return this.http.post<Item>(this.api, dados);
  }

  atualizar(id: number, dados: ItemEntrada) {
    return this.http.put<Item>(`${this.api}/${id}`, dados);
  }

  excluir(id: number) {
    return this.http.delete<void>(`${this.api}/${id}`);
  }
}
