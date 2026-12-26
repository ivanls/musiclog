import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Auth } from '../../core/auth';
import { User } from '../../models/auth.models';

@Component({
  selector: 'app-account',
  imports: [RouterLink, FormsModule],
  templateUrl: './account.html',
  styleUrl: './account.css',
})
export class Account implements OnInit {
  private readonly auth = inject(Auth);

  user = signal<User | null>(null);
  loading = signal(true);
  deleting = signal(false);
  error = signal('');

  changingPassword = signal(false);
  passwordError = signal('');
  passwordSuccess = signal('');
  showPasswordForm = signal(false);

  currentPassword = '';
  newPassword = '';
  confirmPassword = '';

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

  changePassword(): void {
    this.passwordError.set('');
    this.passwordSuccess.set('');

    if (!this.currentPassword) {
      this.passwordError.set('Introduce tu contraseña actual');
      return;
    }
    if (this.newPassword.length < 8) {
      this.passwordError.set('La nueva contraseña debe tener al menos 8 caracteres');
      return;
    }
    if (this.newPassword !== this.confirmPassword) {
      this.passwordError.set('Las contraseñas no coinciden');
      return;
    }

    this.changingPassword.set(true);

    this.auth
      .changePassword({
        currentPassword: this.currentPassword,
        newPassword: this.newPassword,
      })
      .subscribe({
        next: () => {
          this.changingPassword.set(false);
          this.passwordSuccess.set('Contraseña actualizada');
          this.currentPassword = '';
          this.newPassword = '';
          this.confirmPassword = '';
        },
        error: (err) => {
          this.changingPassword.set(false);
          this.passwordError.set(
            err.error?.message ?? 'No se pudo cambiar la contraseña'
          );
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

  togglePasswordForm(): void {
    this.showPasswordForm.set(!this.showPasswordForm());
  }
}