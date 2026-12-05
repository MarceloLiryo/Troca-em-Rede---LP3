import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';

import { SessaoService } from './services/sessao-service';

export const sessaoGuard: CanActivateFn = () => {
  const sessao = inject(SessaoService);
  const router = inject(Router);

  return sessao.carregar().pipe(
    map((conta) => (conta ? true : router.createUrlTree(['/entrar']))),
    catchError(() => of(router.createUrlTree(['/entrar']))),
  );
};
