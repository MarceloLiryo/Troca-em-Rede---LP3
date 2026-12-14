import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

import { ItemDesejo } from '../models/desejo';

@Injectable({ providedIn: 'root' })
export class DesejoService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/desejos';

  listar() {
    return this.http.get<ItemDesejo[]>(this.api);
  }

  adicionar(itemId: number) {
    return this.http.post<ItemDesejo>(`${this.api}/${itemId}`, null);
  }

  remover(itemId: number) {
    return this.http.delete<void>(`${this.api}/${itemId}`);
  }
}
