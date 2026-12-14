import { Routes } from '@angular/router';
import { authGuard, guestGuard, roleGuard } from './core/auth.guard';
import { Shell } from './layout/shell';

const manage = roleGuard('ADMIN', 'MANAGER');

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    title: 'Connexion · Zaitra',
    loadComponent: () => import('./features/login/login').then((m) => m.Login),
  },
  {
    path: '',
    component: Shell,
    canActivate: [authGuard],
    children: [
      {
        path: '',
        title: 'Tableau de bord · Zaitra',
        loadComponent: () => import('./features/dashboard/dashboard').then((m) => m.Dashboard),
      },
      {
        path: 'statistics',
        title: 'Statistiques · Zaitra',
        loadComponent: () => import('./features/statistics/statistics').then((m) => m.Statistics),
      },
      {
        path: 'orders',
        title: 'Commandes · Zaitra',
        loadComponent: () => import('./features/orders/order-list').then((m) => m.OrderList),
      },
      {
        path: 'orders/delayed',
        title: 'Retards · Zaitra',
        loadComponent: () => import('./features/orders/delayed-orders').then((m) => m.DelayedOrders),
      },
      {
        path: 'orders/new',
        canActivate: [manage],
        title: 'Nouvelle commande · Zaitra',
        loadComponent: () => import('./features/orders/order-form').then((m) => m.OrderForm),
      },
      {
        path: 'orders/:id/edit',
        canActivate: [manage],
        title: 'Modifier la commande · Zaitra',
        loadComponent: () => import('./features/orders/order-form').then((m) => m.OrderForm),
      },
      {
        path: 'orders/:id',
        title: 'Commande · Zaitra',
        loadComponent: () => import('./features/orders/order-detail').then((m) => m.OrderDetail),
      },
      {
        path: 'clients',
        title: 'Clients · Zaitra',
        loadComponent: () => import('./features/clients/client-list').then((m) => m.ClientList),
      },
      {
        path: 'clients/new',
        canActivate: [manage],
        title: 'Nouveau client · Zaitra',
        loadComponent: () => import('./features/clients/client-form').then((m) => m.ClientForm),
      },
      {
        path: 'clients/:id/edit',
        canActivate: [manage],
        title: 'Modifier le client · Zaitra',
        loadComponent: () => import('./features/clients/client-form').then((m) => m.ClientForm),
      },
      {
        path: 'products',
        title: 'Produits · Zaitra',
        loadComponent: () => import('./features/products/product-list').then((m) => m.ProductList),
      },
      {
        path: 'products/new',
        canActivate: [manage],
        title: 'Nouveau produit · Zaitra',
        loadComponent: () => import('./features/products/product-form').then((m) => m.ProductForm),
      },
      {
        path: 'products/:id/edit',
        canActivate: [manage],
        title: 'Modifier le produit · Zaitra',
        loadComponent: () => import('./features/products/product-form').then((m) => m.ProductForm),
      },
      {
        path: 'forbidden',
        title: 'Accès refusé · Zaitra',
        loadComponent: () => import('./features/errors/not-found').then((m) => m.Forbidden),
      },
      {
        path: '**',
        title: 'Page introuvable · Zaitra',
        loadComponent: () => import('./features/errors/not-found').then((m) => m.NotFound),
      },
    ],
  },
];
