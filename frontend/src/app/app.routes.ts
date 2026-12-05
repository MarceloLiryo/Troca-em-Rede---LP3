import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    loadComponent: () => import('./inicio/pages/inicio/inicio').then((modulo) => modulo.Inicio),
  },
  {
    path: 'usuarios',
    loadChildren: () =>
      import('./usuarios/usuarios.routes').then((modulo) => modulo.usuariosRoutes),
  },
  { path: '**', redirectTo: '' },
];
