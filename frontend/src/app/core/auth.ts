import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { LoginRequest, AuthResponse, RegisterRequest } from '../models/auth.models';

@Injectable({ providedIn: 'root' })
export class Auth {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  readonly isLoggedIn = signal(!!localStorage.getItem('token'));
  readonly username = signal(localStorage.getItem('username') ?? '');

  login(request: LoginRequest) {
    return this.http
      .post<AuthResponse>('/auth/login', request)
      .pipe(tap((response) => this.handleAuth(response)));
  }

  register(request: RegisterRequest) {
    return this.http
      .post<AuthResponse>('/auth/register', request)
      .pipe(tap((response) => this.handleAuth(response)));
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    this.isLoggedIn.set(false);
    this.username.set('');
    this.router.navigateByUrl('/login');
  }

  private handleAuth(response: AuthResponse) {
    localStorage.setItem('token', response.token);
    localStorage.setItem('username', response.user.username);
    this.isLoggedIn.set(true);
    this.username.set(response.user.username);
  }
}
