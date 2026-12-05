import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { SessaoService } from '../../../sessao/services/sessao-service';

@Component({
  selector: 'app-cabecalho',
  imports: [RouterLink, MatButtonModule, MatIconModule],
  templateUrl: './cabecalho.html',
  styleUrl: './cabecalho.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Cabecalho {
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly sessao = inject(SessaoService);
  protected readonly saindo = signal(false);
  protected readonly erro = signal('');

  constructor() {
    this.sessao
      .carregar()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        error: () => this.sessao.esquecerConta(),
      });
  }

  protected sair(): void {
    this.saindo.set(true);
    this.erro.set('');
    this.sessao
      .sair()
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.saindo.set(false)),
      )
      .subscribe({
        next: () => void this.router.navigate(['/']),
        error: () => this.erro.set('Não foi possível sair. Tente novamente.'),
      });
  }
}
