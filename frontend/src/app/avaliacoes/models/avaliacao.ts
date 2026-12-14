export interface AvaliacaoEntrada {
  nota: number;
  comentario: string | null;
}

export interface Avaliacao {
  id: number;
  propostaId: number;
  avaliadorId: number;
  avaliadorNome: string;
  avaliadoId: number;
  avaliadoNome: string;
  nota: number;
  comentario: string | null;
  criadaEm: string;
}

export interface ResumoAvaliacoes {
  usuarioId: number;
  usuarioNome: string;
  mediaNotas: number | null;
  totalAvaliacoes: number;
  avaliacoes: Avaliacao[];
}
