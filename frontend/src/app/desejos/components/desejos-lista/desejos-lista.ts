import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { RouterLink } from '@angular/router';

import { estadosConservacao, statusItem } from '../../../itens/models/item';
import { ItemDesejo } from '../../models/desejo';

@Component({
  selector: 'app-desejos-lista',
  imports: [DatePipe, MatButtonModule, MatCardModule, RouterLink],
  templateUrl: './desejos-lista.html',
  styleUrl: './desejos-lista.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DesejosLista {
  readonly desejos = input.required<ItemDesejo[]>();
  readonly removendo = input(false);
  readonly remover = output<ItemDesejo>();

  protected readonly estadosConservacao = estadosConservacao;
  protected readonly statusItem = statusItem;
}
