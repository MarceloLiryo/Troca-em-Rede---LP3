import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { finalize } from 'rxjs';

import { SessaoService } from '../../../sessao/services/sessao-service';
import { mensagemErroDaApi } from '../../../shared/http/mensagem-erro';
import { Avaliacao } from '../../models/avaliacao';
import { AvaliacaoService } from '../../services/avaliacao-service';

export interface DadosAvaliacaoDialog {
  propostaId: number;
  outraPessoa: string;
  itemTitulo: string;
}

@Component({
  selector: 'app-avaliacao-dialog',
  imports: [
    DatePipe,
    ReactiveFormsModule,
    MatButtonModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressSpinnerModule,
    MatSelectModule,
  ],
  templateUrl: './avaliacao-dialog.html',
  styleUrl: './avaliacao-dialog.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AvaliacaoDialog {
  protected readonly dados = inject<DadosAvaliacaoDialog>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<AvaliacaoDialog, boolean>);
  private readonly service = inject(AvaliacaoService);
  private readonly sessao = inject(SessaoService);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly notas = [5, 4, 3, 2, 1];
  protected readonly avaliacoes = signal<Avaliacao[]>([]);
  protected readonly carregando = signal(false);
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');

  protected readonly jaAvaliou = computed(() => {
    const contaId = this.sessao.conta()?.id;
    return contaId !== undefined && this.avaliacoes().some((a) => a.avaliadorId === contaId);
  });

  protected readonly form = this.fb.group({
    nota: this.fb.control<number | null>(5, [Validators.required, Validators.min(1), Validators.max(5)]),
    comentario: this.fb.nonNullable.control('', [Validators.maxLength(500)]),
  });

  constructor() {
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.erro.set('');
    this.service
      .listarPorProposta(this.dados.propostaId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.carregando.set(false)),
      )
      .subscribe({
        next: (lista) => this.avaliacoes.set(lista),
        error: (erro: unknown) =>
          this.erro.set(mensagemErroDaApi(erro, 'Não foi possível carregar as avaliações desta troca.')),
      });
  }

  protected enviar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { nota, comentario } = this.form.getRawValue();
    if (nota === null) return;

    this.enviando.set(true);
    this.erro.set('');
    this.service
      .criar(this.dados.propostaId, {
        nota,
        comentario: comentario.trim() || null,
      })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.enviando.set(false)),
      )
      .subscribe({
        next: (criada) => {
          this.avaliacoes.update((lista) => [...lista, criada]);
          this.dialogRef.close(true);
        },
        error: (erro: unknown) =>
          this.erro.set(mensagemErroDaApi(erro, 'Não foi possível registrar a avaliação.')),
      });
  }
}
