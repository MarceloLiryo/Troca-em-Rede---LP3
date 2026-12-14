import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { finalize } from 'rxjs';

import { SessaoService } from '../../../sessao/services/sessao-service';
import { mensagemErroDaApi } from '../../../shared/http/mensagem-erro';
import { MensagemProposta, PropostaService, StatusProposta } from '../../services/proposta-service';

export interface DadosMensagensDialog {
  propostaId: number;
  itemTitulo: string;
  outraPessoa: string;
  status: StatusProposta;
}

@Component({
  selector: 'app-mensagens-dialog',
  imports: [
    DatePipe,
    ReactiveFormsModule,
    MatButtonModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './mensagens-dialog.html',
  styleUrl: './mensagens-dialog.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MensagensDialog {
  protected readonly dados = inject<DadosMensagensDialog>(MAT_DIALOG_DATA);
  private readonly service = inject(PropostaService);
  protected readonly sessao = inject(SessaoService);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly podeEnviar =
    this.dados.status === 'PENDENTE' || this.dados.status === 'ACEITA';
  protected readonly mensagens = signal<MensagemProposta[]>([]);
  protected readonly carregando = signal(false);
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');

  protected readonly form = this.fb.group({
    conteudo: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(500)]),
  });

  constructor() {
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.erro.set('');
    this.service
      .listarMensagens(this.dados.propostaId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.carregando.set(false)),
      )
      .subscribe({
        next: (lista) => this.mensagens.set(lista),
        error: (erro: unknown) =>
          this.erro.set(mensagemErroDaApi(erro, 'Não foi possível carregar as mensagens.')),
      });
  }

  protected enviar(): void {
    const texto = this.form.controls.conteudo.value.trim();
    if (!texto || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.erro.set('');
    this.service
      .enviarMensagem(this.dados.propostaId, texto)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.enviando.set(false)),
      )
      .subscribe({
        next: (nova) => {
          this.mensagens.update((lista) => [...lista, nova]);
          this.form.reset();
        },
        error: (erro: unknown) =>
          this.erro.set(mensagemErroDaApi(erro, 'Não foi possível enviar a mensagem.')),
      });
  }
}
