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
  { path: '**', redirectTo: '' },
];
