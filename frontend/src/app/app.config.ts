import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    //parameter arrives as a component .any route parameter is automatically passed to a component input with the same name.
    provideRouter(routes, withComponentInputBinding()),
    // registers HttpClient so any service can inject it
    // without this inject(HttpClient) fails with a NullInjectorError
    provideHttpClient(),
  ]
};
