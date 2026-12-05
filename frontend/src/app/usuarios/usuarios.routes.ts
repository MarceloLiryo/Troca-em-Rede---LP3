import { Routes } from '@angular/router';

export const usuariosRoutes: Routes = [
  {
    path: '',
    pathMatch: 'full',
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
    title: 'Editar usuário | Troca em Rede',
    loadComponent: () =>
      import('./pages/usuario-form/usuario-form').then((modulo) => modulo.UsuarioForm),
  },
];
