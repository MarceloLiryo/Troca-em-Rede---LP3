import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';

export interface DadosConfirmacao {
  titulo: string;
  mensagem: string;
  acao: string;
}

@Component({
  selector: 'app-confirmacao',
  imports: [MatButtonModule, MatDialogModule],
  templateUrl: './confirmacao.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Confirmacao {
  protected readonly dados = inject<DadosConfirmacao>(MAT_DIALOG_DATA);
}
