import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { RouterLink } from '@angular/router';

import { Usuario } from '../../models/usuario';

@Component({
  selector: 'app-usuarios-lista',
  imports: [MatButtonModule, MatCardModule, RouterLink],
  templateUrl: './usuarios-lista.html',
  styleUrl: './usuarios-lista.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UsuariosLista {
  readonly usuarios = input.required<Usuario[]>();
  readonly contaId = input.required<number | undefined>();
  readonly excluindo = input(false);
  readonly excluir = output<Usuario>();
}
