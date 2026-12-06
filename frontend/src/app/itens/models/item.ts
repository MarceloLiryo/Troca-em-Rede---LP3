export const estadosConservacao = {
  NOVO: 'Novo',
  COMO_NOVO: 'Como novo',
  BOM: 'Bom',
  REGULAR: 'Regular',
};

export const statusItem = {
  DISPONIVEL: 'Disponível',
  RESERVADO: 'Reservado',
  TROCADO: 'Trocado',
};

export type EstadoConservacao = keyof typeof estadosConservacao;
export type StatusItem = keyof typeof statusItem;

export interface ItemEntrada {
  titulo: string;
  descricao: string;
  categoriaId: number;
  estadoConservacao: EstadoConservacao;
  fotoUrl: string | null;
}

export interface Item extends ItemEntrada {
  id: number;
  categoriaNome: string;
  status: StatusItem;
}
