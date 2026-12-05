import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { switchMap, tap } from 'rxjs';

interface Sessao {
  id: number;
  nome: string;
  email: string;
}

@Injectable({ providedIn: 'root' })
export class SessaoService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/sessao';
  private readonly estado = signal<Sessao | null>(null);
  readonly conta = this.estado.asReadonly();

  carregar() {
    return this.http.get<Sessao | null>(this.api).pipe(tap((conta) => this.estado.set(conta)));
  }

  entrar(email: string, senha: string) {
    const dados = new HttpParams().set('email', email).set('senha', senha);
    return this.carregar().pipe(
      switchMap(() => this.http.post<void>(this.api, dados)),
      switchMap(() => this.carregar()),
    );
  }

  sair() {
    return this.http.delete<void>(this.api).pipe(tap(() => this.esquecerConta()));
  }

  esquecerConta(): void {
    this.estado.set(null);
  }
}
