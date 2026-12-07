export interface UsuarioEntrada {
  nome: string;
  email: string;
  cidade: string;
  telefone: string;
}

export interface Usuario extends UsuarioEntrada {
  id: number;
}

export type UsuarioResumo = Pick<Usuario, 'id' | 'nome' | 'cidade'>;
