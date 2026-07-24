import { Routes } from '@angular/router';
import { Passport } from './passport/passport';
import { CountryPage } from './country/country';
import { Auth } from './auth/auth';
import { Profile } from './profile/profile';
import { authGuard } from './auth.guard';

export const routes: Routes = [
  { path: 'login', component: Auth },
  { path: '', component: Passport, canActivate: [authGuard] },
  { path: 'country/:code', component: CountryPage, canActivate: [authGuard] },
  { path: 'user/:username', component: Profile, canActivate: [authGuard] },
  { path: '**', redirectTo: '' },
];
