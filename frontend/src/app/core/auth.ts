import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import {
  LoginRequest,
  AuthResponse,
  RegisterRequest,
  User,
  ChangePasswordRequest,
} from '../models/auth.models';

@Injectable({ providedIn: 'root' })
export class Auth {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  readonly isLoggedIn = signal(!!localStorage.getItem('token'));
  readonly username = signal(localStorage.getItem('username') ?? '');

  constructor() {
    const token = localStorage.getItem('token');
    if (token && this.isTokenExpired(token)) {
      this.clearSession();
    }
  }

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
    this.clearSession();
    this.router.navigateByUrl('/login');
  }

  private handleAuth(response: AuthResponse) {
    localStorage.setItem('token', response.token);
    localStorage.setItem('username', response.user.username);
    this.isLoggedIn.set(true);
    this.username.set(response.user.username);
  }

  private clearSession(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    this.isLoggedIn.set(false);
    this.username.set('');
  }

  private isTokenExpired(token: string): boolean {
    try {
      const parts = token.split('.');
      if (parts.length !== 3) {
        return true;
      }

      const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
      const padded = base64.padEnd(Math.ceil(base64.length / 4) * 4, '=');
      const payload = JSON.parse(atob(padded)) as { exp?: number };

      return typeof payload.exp !== 'number' || payload.exp * 1000 <= Date.now();
    } catch {
      return true;
    }
  }

  getMe() {
    return this.http.get<User>('/auth/me');
  }

  deleteAccount() {
    return this.http.delete<void>('/auth/me').pipe(
      tap(() => {
        this.clearSession();
        this.router.navigateByUrl('/');
      }),
    );
  }

  changePassword(request: ChangePasswordRequest) {
    return this.http.patch<void>('/auth/me/password', request);
  }
}
