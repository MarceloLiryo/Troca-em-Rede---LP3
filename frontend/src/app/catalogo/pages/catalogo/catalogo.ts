import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ActivatedRoute, ParamMap, Router } from '@angular/router';
import { catchError, EMPTY, finalize, map, Observable, startWith, Subject, switchMap, tap } from 'rxjs';

import { Categoria } from '../../../categorias/models/categoria';
import { CategoriaService } from '../../../categorias/services/categoria-service';
import { DesejoService } from '../../../desejos/services/desejo-service';
import { ItensLista } from '../../../itens/components/itens-lista/itens-lista';
import { EstadoConservacao, estadosConservacao, Item } from '../../../itens/models/item';
import { SessaoService } from '../../../sessao/services/sessao-service';
import { mensagemErroDaApi } from '../../../shared/http/mensagem-erro';
import { CatalogoService, FiltrosCatalogo, PaginaCatalogo } from '../../services/catalogo-service';

@Component({
  selector: 'app-catalogo',
  imports: [
    ReactiveFormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
    ItensLista,
  ],
  templateUrl: './catalogo.html',
  styleUrl: './catalogo.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Catalogo {
  private readonly formBuilder = inject(FormBuilder);
  private readonly catalogo = inject(CatalogoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly desejoService = inject(DesejoService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly atualizar = new Subject<void>();
  protected readonly sessao = inject(SessaoService);
  private filtrosAtivos: FiltrosCatalogo = {
    busca: '',
    categoriaId: null,
    estadoConservacao: null,
    pagina: 0,
  };

  protected readonly carregando = signal(false);
  protected readonly erro = signal('');
  protected readonly erroCategorias = signal(false);
  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly resultado = signal<PaginaCatalogo | null>(null);
  protected readonly favoritosIds = signal<number[]>([]);
  protected readonly favoritoAnimadoId = signal<number | null>(null);
  protected readonly salvandoFavorito = signal(false);
  protected readonly estados = Object.entries(estadosConservacao);

  protected readonly form = this.formBuilder.group({
    busca: this.formBuilder.nonNullable.control(''),
    categoriaId: this.formBuilder.control<number | null>(null),
    estadoConservacao: this.formBuilder.control<EstadoConservacao | null>(null),
  });

  constructor() {
    this.carregarCategorias();
    this.carregarFavoritos();

    this.route.queryParamMap
      .pipe(
        map((params) => this.lerFiltros(params)),
        tap((filtros) => {
          this.filtrosAtivos = filtros;
          this.form.reset(filtros);
        }),
        switchMap((filtros) =>
          this.atualizar.pipe(
            startWith(undefined),
            switchMap(() => this.consultar(filtros)),
          ),
        ),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((resultado) => {
        this.resultado.set(resultado);
        if (resultado.itens.length === 0 && resultado.pagina > 0) {
          this.mudarPagina(Math.max(0, resultado.totalPaginas - 1));
        }
      });
  }

  protected buscar(): void {
    this.navegar({ ...this.form.getRawValue(), pagina: 0 });
  }

  protected limpar(): void {
    this.form.reset();
    this.buscar();
  }

  protected mudarPagina(pagina: number): void {
    this.navegar({ ...this.filtrosAtivos, pagina });
  }

  protected tentarNovamente(): void {
    this.atualizar.next();
  }

  protected alternarFavorito(item: Item): void {
    const jaFavoritado = this.favoritosIds().includes(item.id);
    this.salvandoFavorito.set(true);
    const acao: Observable<unknown> = jaFavoritado
      ? this.desejoService.remover(item.id)
      : this.desejoService.adicionar(item.id);
    acao
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.salvandoFavorito.set(false)),
      )
      .subscribe({
        next: () => {
          this.favoritosIds.update((atual) =>
            jaFavoritado ? atual.filter((id) => id !== item.id) : [...atual, item.id],
          );
          this.favoritoAnimadoId.set(jaFavoritado ? null : item.id);
          this.snackBar.open(
            jaFavoritado ? 'Anúncio removido dos favoritos.' : 'Anúncio salvo na lista de desejos.',
            'Fechar',
            { duration: 3000 },
          );
        },
        error: (erro: unknown) =>
          this.snackBar.open(
            mensagemErroDaApi(erro, 'Não foi possível atualizar seus favoritos.'),
            'Fechar',
            { duration: 4000 },
          ),
      });
  }

  private carregarFavoritos(): void {
    if (!this.sessao.conta()) {
      this.favoritosIds.set([]);
      return;
    }
    this.desejoService
      .listar()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (lista) => this.favoritosIds.set(lista.map((d) => d.itemId)),
        error: () => this.favoritosIds.set([]),
      });
  }

  protected carregarCategorias(): void {
    this.erroCategorias.set(false);
    this.categoriaService
      .listar()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (categorias) => this.categorias.set(categorias),
        error: () => this.erroCategorias.set(true),
      });
  }

  private consultar(filtros: FiltrosCatalogo) {
    this.favoritoAnimadoId.set(null);
    this.carregando.set(true);
    this.erro.set('');
    return this.catalogo.listar(filtros).pipe(
      catchError((erro: unknown) => {
        this.erro.set(mensagemErroDaApi(erro, 'Não foi possível carregar os anúncios.'));
        return EMPTY;
      }),
      finalize(() => this.carregando.set(false)),
    );
  }

  private lerFiltros(params: ParamMap): FiltrosCatalogo {
    const categoriaId = Number(params.get('categoriaId'));
    const pagina = Number(params.get('pagina'));
    const estado = params.get('estadoConservacao');

    return {
      busca: (params.get('busca') ?? '').trim().slice(0, 120),
      categoriaId: Number.isSafeInteger(categoriaId) && categoriaId > 0 ? categoriaId : null,
      estadoConservacao:
        estado && Object.hasOwn(estadosConservacao, estado) ? (estado as EstadoConservacao) : null,
      pagina: Number.isSafeInteger(pagina) && pagina >= 0 ? pagina : 0,
    };
  }

  private navegar(filtros: FiltrosCatalogo): void {
    void this.router
      .navigate([], {
        relativeTo: this.route,
        queryParams: {
          busca: filtros.busca.trim() || null,
          categoriaId: filtros.categoriaId,
          estadoConservacao: filtros.estadoConservacao,
          pagina: filtros.pagina || null,
        },
      })
      .then((navegou) => {
        if (!navegou) {
          this.tentarNovamente();
        }
      });
  }
}
