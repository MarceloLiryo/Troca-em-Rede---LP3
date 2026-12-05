import { Routes } from '@angular/router';

import { sessaoGuard } from '../sessao/sessao-guard';

export const usuariosRoutes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    canActivate: [sessaoGuard],
    title: 'Usuários | Troca em Rede',
    loadComponent: () => import('./pages/usuarios/usuarios').then((modulo) => modulo.Usuarios),
  },
  {
    path: 'novo',
    title: 'Novo usuário | Troca em Rede',
    loadComponent: () =>
      import('./pages/usuario-form/usuario-form').then((modulo) => modulo.UsuarioForm),
  },
  {
    path: 'edit/:id',
    canActivate: [sessaoGuard],
    title: 'Editar usuário | Troca em Rede',
    loadComponent: () =>
      import('./pages/usuario-form/usuario-form').then((modulo) => modulo.UsuarioForm),
  },
];
