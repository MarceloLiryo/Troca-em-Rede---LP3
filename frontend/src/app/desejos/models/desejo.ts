import { EstadoConservacao, StatusItem } from '../../itens/models/item';

export interface ItemDesejo {
  id: number;
  itemId: number;
  titulo: string;
  descricao: string;
  categoriaNome: string;
  estadoConservacao: EstadoConservacao;
  fotoUrl: string | null;
  status: StatusItem;
  proprietarioNome: string;
  salvoEm: string;
}
