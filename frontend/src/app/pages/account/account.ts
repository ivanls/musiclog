import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Auth } from '../../core/auth';
import { User } from '../../models/auth.models';

@Component({
  selector: 'app-account',
  imports: [RouterLink],
  templateUrl: './account.html',
  styleUrl: './account.css',
})
export class Account implements OnInit {
  private readonly auth = inject(Auth);

  user = signal<User | null>(null);
  loading = signal(true);
  deleting = signal(false);
  error = signal('');

  ngOnInit(): void {
    this.auth.getMe().subscribe({
      next: (user) => {
        this.user.set(user);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.error?.message ?? 'No se pudo cargar tu cuenta');
        this.loading.set(false);
      },
    });
  }

  deleteAccount(): void {
    const confirmed = confirm(
      'Esto borrará tu cuenta, tus reseñas y tus escuchas. No se puede deshacer. ¿Continuar?'
    );

    if (!confirmed) {
      return;
    }

    this.deleting.set(true);
    this.error.set('');

    this.auth.deleteAccount().subscribe({
      error: (err) => {
        this.error.set(err.error?.message ?? 'No se pudo eliminar la cuenta');
        this.deleting.set(false);
      },
    });
  }
}