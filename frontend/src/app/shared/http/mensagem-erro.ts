import { HttpErrorResponse } from '@angular/common/http';

export function mensagemErroDaApi(erro: unknown, padrao: string): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }

  return padrao;
}
