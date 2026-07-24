import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-auth',
  imports: [FormsModule],
  templateUrl: './auth.html',
  styleUrl: './auth.css',
})
export class Auth {
  private auth = inject(AuthService);
  private router = inject(Router);

  mode = signal<'login' | 'register'>('login');

  username = '';
  password = '';
  error = signal<string | null>(null);
  submitting = signal(false);

  toggleMode(): void {
    this.mode.set(this.mode() === 'login' ? 'register' : 'login');
    this.error.set(null);
  }

  submit(): void {
    if (!this.username.trim() || !this.password.trim()) {
      this.error.set('Remplis le nom d\'utilisateur et le mot de passe.');
      return;
    }
    this.submitting.set(true);
    this.error.set(null);

    const request$ =
      this.mode() === 'login'
        ? this.auth.login(this.username, this.password)
        : this.auth.register(this.username, this.password);

    request$.subscribe({
      next: () => {
        this.submitting.set(false);
        this.router.navigate(['/']);
      },
      error: (err: HttpErrorResponse) => {
        this.submitting.set(false);
        this.error.set(this.messageFor(err));
      },
    });
  }

  private messageFor(err: HttpErrorResponse): string {
    switch (err.status) {
      case 409:
        return 'Ce nom d\'utilisateur est déjà pris.';
      case 401:
        return 'Nom d\'utilisateur ou mot de passe incorrect.';
      case 400:
        return 'Nom (3 caractères min.) et mot de passe (6 min.) requis.';
      case 0:
        return 'Impossible de contacter le serveur (est-il démarré ?).';
      default:
        return 'Une erreur est survenue. Réessaie.';
    }
  }
}
