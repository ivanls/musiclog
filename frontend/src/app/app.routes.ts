import { Routes } from '@angular/router';
import { Login } from './pages/login/login';
import { Home } from './pages/home/home';
import { MyReviews } from './pages/my-reviews/my-reviews';
import { authGuard } from './core/auth-guard';
import { Register } from './pages/register/register';
import { AlbumDetail } from './pages/album-detail/album-detail';
import { ArtistDetail } from './pages/artist-detail/artist-detail';
import { MyListens } from './pages/my-listens/my-listens';
import { Account } from './pages/account/account';
import { Privacy } from './pages/privacy/privacy';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'login', component: Login },
  { path: 'me', component: MyReviews, canActivate: [authGuard] },
  { path: 'listens', component: MyListens, canActivate: [authGuard] },
  { path: 'register', component: Register },
  { path: 'album/:id', component: AlbumDetail },
  { path: 'artist/:id', component: ArtistDetail },
  { path: 'cuenta', component: Account, canActivate: [authGuard] },
{ path: 'privacidad', component: Privacy },
  
];
