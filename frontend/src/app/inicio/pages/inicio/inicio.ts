import { AsyncPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RouterLink } from '@angular/router';
import { catchError, interval, map, of, startWith, Subject, switchMap } from 'rxjs';

import { Categoria } from '../../../categorias/models/categoria';
import { CategoriaService } from '../../../categorias/services/categoria-service';
import { VideoAbertura } from '../../components/video-abertura/video-abertura';

type EstadoCategorias =
  { tipo: 'carregando' } | { tipo: 'sucesso'; categorias: Categoria[] } | { tipo: 'erro' };

@Component({
  selector: 'app-inicio',
  imports: [
    AsyncPipe,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    MatProgressSpinnerModule,
    RouterLink,
    VideoAbertura,
  ],
  templateUrl: './inicio.html',
  styleUrl: './inicio.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Inicio {
  private readonly categoriaService = inject(CategoriaService);
  private readonly atualizarCategorias = new Subject<void>();

  protected readonly fotos = [
    'imagens/objetos-para-troca.webp',
    'imagens/trocas-casa-e-jardim.webp',
    'imagens/trocas-esporte-e-lazer.webp',
  ];
  protected readonly fotoAtual = signal(0);
  protected readonly fotosPausadas = signal(false);
  protected readonly orbitaPausada = signal(false);

  protected readonly icones: Partial<Record<string, string>> = {
    CASA_E_JARDIM: 'yard',
    ELETRONICOS: 'headphones',
    ESPORTE_E_LAZER: 'sports_basketball',
    LIVROS: 'auto_stories',
    MODA_E_ACESSORIOS: 'checkroom',
  };

  protected readonly estadoCategorias$ = this.atualizarCategorias.pipe(
    startWith(undefined),
    switchMap(() =>
      this.categoriaService.listar().pipe(
        map((categorias): EstadoCategorias => ({ tipo: 'sucesso', categorias })),
        catchError(() => of<EstadoCategorias>({ tipo: 'erro' })),
        startWith<EstadoCategorias>({ tipo: 'carregando' }),
      ),
    ),
  );

  constructor() {
    interval(7000)
      .pipe(takeUntilDestroyed())
      .subscribe(() => {
        if (!this.fotosPausadas()) {
          this.fotoAtual.update((indice) => (indice + 1) % this.fotos.length);
        }
      });
  }

  protected recarregarCategorias(): void {
    this.atualizarCategorias.next();
  }
}
