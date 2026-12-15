import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';

import { estadosConservacao, Item, statusItem } from '../../models/item';

@Component({
  selector: 'app-itens-lista',
  imports: [MatButtonModule, MatCardModule, MatIconModule, RouterLink],
  templateUrl: './itens-lista.html',
  styleUrl: './itens-lista.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ItensLista {
  readonly itens = input.required<Item[]>();
  readonly permiteGerenciar = input(false);
  readonly permitePropor = input(false);
  readonly itensPropriosIds = input<number[]>([]);
  readonly favoritosIds = input<number[]>([]);
  readonly favoritoAnimadoId = input<number | null>(null);
  readonly salvandoFavorito = input(false);
  readonly excluindo = input(false);
  readonly excluir = output<Item>();
  readonly alternarFavorito = output<Item>();

  protected readonly estadosConservacao = estadosConservacao;
  protected readonly statusItem = statusItem;
}
