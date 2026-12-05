import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Auth } from '../../core/auth';

@Component({
  imports: [FormsModule],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {
  private readonly auth = inject(Auth);
  private readonly router = inject(Router);

  identifier = '';
  password = '';
  error = signal('');

  submit() {
    this.error.set('');

    this.auth
      .login({
        identifier: this.identifier,
        password: this.password,
      })
      .subscribe({
        next: () => this.router.navigateByUrl('/'),
        error: (err) => this.error.set(err.error?.message ?? 'No se pudo iniciar sesión'),
      });
  }
}
