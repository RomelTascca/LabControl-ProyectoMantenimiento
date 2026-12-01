import { Routes } from '@angular/router';

import { Login } from './login/login';
import { Registro } from './registro/registro';
import { Inicio } from './inicio/inicio';
import { Laboratorios } from './laboratorios/laboratorios';
import { Equipos } from './equipos/equipos';
import { Solicitudes } from './solicitudes/solicitudes';

import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'inicio',
    pathMatch: 'full'
  },
  {
    path: 'login',
    component: Login
  },
  {
    path: 'registro',
    component: Registro
  },
  {
    path: 'inicio',
    component: Inicio,
    canActivate: [authGuard]
  },
  {
  path: 'laboratorios',
  component: Laboratorios,
  canActivate: [authGuard]
  },
  {
  path: 'equipos',
  component: Equipos,
  canActivate: [authGuard]
  },
  {
  path: 'solicitudes',
  component: Solicitudes,
  canActivate: [authGuard]
  },
  {
    path: '**',
    redirectTo: 'inicio'
  }
];