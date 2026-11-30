import { Routes } from '@angular/router';
import { Login } from './pages/login/login';
import { Home } from './pages/home/home';
import { MyReviews } from './pages/my-reviews/my-reviews';
import { authGuard } from './core/auth-guard';

export const routes: Routes = [
    {path: '', component: Home },
    {path: 'login', component: Login },
    {path: 'me', component: MyReviews, canActivate: [authGuard]},
];
