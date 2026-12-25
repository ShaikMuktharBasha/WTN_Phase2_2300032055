import {bootstrapApplication} from '@angular/platform-browser';
import {AppComponent,routes} from './app/app';
import {provideHttpClient} from '@angular/common/http';
import {provideRouter} from '@angular/router';
bootstrapApplication(AppComponent,{providers:[provideHttpClient(),provideRouter(routes)]}).catch(error=>console.error(error));
