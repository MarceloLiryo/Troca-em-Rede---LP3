import { Routes } from '@angular/router';

export const itensRoutes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    title: 'Meus anúncios | Troca em Rede',
    loadComponent: () => import('./pages/meus-itens/meus-itens').then((modulo) => modulo.MeusItens),
  },
  {
    path: 'novo',
    title: 'Novo anúncio | Troca em Rede',
    loadComponent: () => import('./pages/item-form/item-form').then((modulo) => modulo.ItemForm),
  },
  {
    path: 'edit/:id',
    title: 'Editar anúncio | Troca em Rede',
    loadComponent: () => import('./pages/item-form/item-form').then((modulo) => modulo.ItemForm),
  },
];
