import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    loadComponent: () => import('./inicio/pages/inicio/inicio').then((modulo) => modulo.Inicio),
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
  { path: '**', redirectTo: '' },
];
