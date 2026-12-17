import { HttpInterceptorFn } from '@angular/common/http';
import { environment } from '../../environments/environment';

export const apiBaseInterceptor: HttpInterceptorFn = (req, next) => {
  const isBackendRequest =
    req.url.startsWith('/api/') || req.url.startsWith('/auth/');

  if (!environment.apiBaseUrl || !isBackendRequest) {
    return next(req);
  }

  return next(req.clone({ url: `${environment.apiBaseUrl}${req.url}` }));
};