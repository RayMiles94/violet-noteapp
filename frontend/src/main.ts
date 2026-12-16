import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient, withInterceptors, HttpInterceptorFn } from '@angular/common/http';
import { App } from './app/app';

const auth: HttpInterceptorFn = (req, next) => {
  const token = sessionStorage.getItem('token');
  return next(token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req);
};

bootstrapApplication(App, { providers: [provideHttpClient(withInterceptors([auth]))] })
  .catch((err) => console.error(err));
