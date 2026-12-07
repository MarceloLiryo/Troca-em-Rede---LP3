import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

import { EstadoConservacao, Item } from '../../itens/models/item';

export interface FiltrosCatalogo {
  busca: string;
  categoriaId: number | null;
  estadoConservacao: EstadoConservacao | null;
  pagina: number;
}

export interface PaginaCatalogo {
  itens: Item[];
  pagina: number;
  totalElementos: number;
  totalPaginas: number;
  itensPropriosIds: number[];
}

@Injectable({ providedIn: 'root' })
export class CatalogoService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/catalogo';

  listar(filtros: FiltrosCatalogo) {
    let params = new HttpParams().set('pagina', filtros.pagina);
    if (filtros.busca) {
      params = params.set('busca', filtros.busca);
    }
    if (filtros.categoriaId !== null) {
      params = params.set('categoriaId', filtros.categoriaId);
    }
    if (filtros.estadoConservacao !== null) {
      params = params.set('estadoConservacao', filtros.estadoConservacao);
    }
    return this.http.get<PaginaCatalogo>(this.api, { params });
  }

  buscarParaTroca(id: number) {
    return this.http.get<Item>(`${this.api}/${id}`);
  }
}
