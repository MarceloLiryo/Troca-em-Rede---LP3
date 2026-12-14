import { Routes } from '@angular/router';

import { sessaoGuard } from './sessao/sessao-guard';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    loadComponent: () => import('./inicio/pages/inicio/inicio').then((modulo) => modulo.Inicio),
  },
  {
    path: 'catalogo',
    title: 'Catálogo | Troca em Rede',
    loadComponent: () =>
      import('./catalogo/pages/catalogo/catalogo').then((modulo) => modulo.Catalogo),
  },
  {
    path: 'entrar',
    title: 'Entrar | Troca em Rede',
    loadComponent: () => import('./sessao/pages/entrar/entrar').then((modulo) => modulo.Entrar),
  },
  {
    path: 'usuarios',
    loadChildren: () =>
      import('./usuarios/usuarios.routes').then((modulo) => modulo.usuariosRoutes),
  },
  {
    path: 'itens',
    canActivateChild: [sessaoGuard],
    loadChildren: () => import('./itens/itens.routes').then((modulo) => modulo.itensRoutes),
  },
  {
    path: 'propostas',
    pathMatch: 'full',
    canActivate: [sessaoGuard],
    title: 'Minhas propostas | Troca em Rede',
    loadComponent: () =>
      import('./propostas/pages/historico-propostas/historico-propostas').then(
        (modulo) => modulo.HistoricoPropostas,
      ),
  },
  {
    path: 'propostas/nova/:id',
    canActivate: [sessaoGuard],
    title: 'Propor troca | Troca em Rede',
    loadComponent: () =>
      import('./propostas/pages/nova-proposta/nova-proposta').then((modulo) => modulo.NovaProposta),
  },
  {
    path: 'desejos',
    canActivate: [sessaoGuard],
    title: 'Lista de desejos | Troca em Rede',
    loadComponent: () =>
      import('./desejos/pages/lista-desejos/lista-desejos').then((modulo) => modulo.ListaDesejos),
  },
  { path: '**', redirectTo: '' },
];
