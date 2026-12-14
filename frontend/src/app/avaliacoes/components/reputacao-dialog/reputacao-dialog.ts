import { DatePipe, DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { finalize } from 'rxjs';

import { mensagemErroDaApi } from '../../../shared/http/mensagem-erro';
import { ResumoAvaliacoes } from '../../models/avaliacao';
import { AvaliacaoService } from '../../services/avaliacao-service';

export interface DadosReputacaoDialog {
  usuarioId: number;
  usuarioNome: string;
}

@Component({
  selector: 'app-reputacao-dialog',
  imports: [DatePipe, DecimalPipe, MatButtonModule, MatDialogModule, MatProgressSpinnerModule],
  templateUrl: './reputacao-dialog.html',
  styleUrl: './reputacao-dialog.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ReputacaoDialog {
  protected readonly dados = inject<DadosReputacaoDialog>(MAT_DIALOG_DATA);
  private readonly service = inject(AvaliacaoService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly resumo = signal<ResumoAvaliacoes | null>(null);
  protected readonly carregando = signal(false);
  protected readonly erro = signal('');

  constructor() {
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.erro.set('');
    this.service
      .resumirPorUsuario(this.dados.usuarioId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.carregando.set(false)),
      )
      .subscribe({
        next: (resumo) => this.resumo.set(resumo),
        error: (erro: unknown) =>
          this.erro.set(mensagemErroDaApi(erro, 'Não foi possível carregar as avaliações do usuário.')),
      });
  }
}
