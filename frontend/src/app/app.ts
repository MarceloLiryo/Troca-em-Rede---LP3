import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { Cabecalho } from './shared/components/cabecalho/cabecalho';

@Component({
  selector: 'app-root',
  imports: [Cabecalho, RouterOutlet],
  templateUrl: './app.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class App {}
