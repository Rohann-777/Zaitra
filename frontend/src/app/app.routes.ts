import { Routes } from '@angular/router';
import { authGuard, guestGuard, roleGuard } from './core/auth.guard';
import { Shell } from './layout/shell';

const manage = roleGuard('ADMIN', 'MANAGER');

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    title: 'Connexion · Textile Orders',
    loadComponent: () => import('./features/login/login').then((m) => m.Login),
  },
  {
    path: '',
    component: Shell,
    canActivate: [authGuard],
    children: [
      {
        path: '',
        title: 'Tableau de bord · Textile Orders',
        loadComponent: () => import('./features/dashboard/dashboard').then((m) => m.Dashboard),
      },
      {
        path: 'statistics',
        title: 'Statistiques · Textile Orders',
        loadComponent: () => import('./features/statistics/statistics').then((m) => m.Statistics),
      },
      {
        path: 'orders',
        title: 'Commandes · Textile Orders',
        loadComponent: () => import('./features/orders/order-list').then((m) => m.OrderList),
      },
      {
        path: 'orders/delayed',
        title: 'Retards · Textile Orders',
        loadComponent: () => import('./features/orders/delayed-orders').then((m) => m.DelayedOrders),
      },
      {
        path: 'orders/new',
        canActivate: [manage],
        title: 'Nouvelle commande · Textile Orders',
        loadComponent: () => import('./features/orders/order-form').then((m) => m.OrderForm),
      },
      {
        path: 'orders/:id/edit',
        canActivate: [manage],
        title: 'Modifier la commande · Textile Orders',
        loadComponent: () => import('./features/orders/order-form').then((m) => m.OrderForm),
      },
      {
        path: 'orders/:id',
        title: 'Commande · Textile Orders',
        loadComponent: () => import('./features/orders/order-detail').then((m) => m.OrderDetail),
      },
      {
        path: 'clients',
        title: 'Clients · Textile Orders',
        loadComponent: () => import('./features/clients/client-list').then((m) => m.ClientList),
      },
      {
        path: 'clients/new',
        canActivate: [manage],
        title: 'Nouveau client · Textile Orders',
        loadComponent: () => import('./features/clients/client-form').then((m) => m.ClientForm),
      },
      {
        path: 'clients/:id/edit',
        canActivate: [manage],
        title: 'Modifier le client · Textile Orders',
        loadComponent: () => import('./features/clients/client-form').then((m) => m.ClientForm),
      },
      {
        path: 'products',
        title: 'Produits · Textile Orders',
        loadComponent: () => import('./features/products/product-list').then((m) => m.ProductList),
      },
      {
        path: 'products/new',
        canActivate: [manage],
        title: 'Nouveau produit · Textile Orders',
        loadComponent: () => import('./features/products/product-form').then((m) => m.ProductForm),
      },
      {
        path: 'products/:id/edit',
        canActivate: [manage],
        title: 'Modifier le produit · Textile Orders',
        loadComponent: () => import('./features/products/product-form').then((m) => m.ProductForm),
      },
      {
        path: 'forbidden',
        title: 'Accès refusé · Textile Orders',
        loadComponent: () => import('./features/errors/not-found').then((m) => m.Forbidden),
      },
      {
        path: '**',
        title: 'Page introuvable · Textile Orders',
        loadComponent: () => import('./features/errors/not-found').then((m) => m.NotFound),
      },
    ],
  },
];
