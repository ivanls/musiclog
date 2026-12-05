import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Auth } from '../../core/auth';

@Component({
  imports: [FormsModule],
  selector: 'app-register',
  styleUrl: './register.css',
  templateUrl: './register.html',
})
export class Register {
  private readonly auth = inject(Auth);
  private readonly router = inject(Router);

  username = '';
  email = '';
  password = '';
  error = signal('');

  submit() {
    this.error.set('');

    this.auth
      .register({
        username: this.username,
        email: this.email,
        password: this.password,
      })
      .subscribe({
        next: () => this.router.navigateByUrl('/'),
        error: (err) => this.error.set(err.error?.message ?? 'No se pudo crear la cuenta'),
      });
  }
}
