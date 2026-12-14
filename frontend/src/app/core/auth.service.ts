import { HttpClient, HttpHeaders } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { CurrentUser, Role } from './models';

const STORAGE_KEY = 'textile.auth';

interface StoredSession {
  token: string;
  user: CurrentUser;
}

/**
 * Authentification HTTP Basic contre l'API Spring (chaine de securite /api/**, sans session).
 * Le jeton (base64 "user:password") est conserve en sessionStorage : il disparait a la
 * fermeture de l'onglet.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly session = signal<StoredSession | null>(readSession());

  readonly user = computed(() => this.session()?.user ?? null);
  readonly isAuthenticated = computed(() => this.session() !== null);
  readonly token = computed(() => this.session()?.token ?? null);

  // Droits calques sur SecurityConfig.apiFilterChain
  readonly canManage = computed(() => this.hasAnyRole('ADMIN', 'MANAGER'));
  readonly canOperate = computed(() => this.hasAnyRole('ADMIN', 'OPERATOR'));

  login(username: string, password: string): Observable<CurrentUser> {
    const token = btoa(unescape(encodeURIComponent(`${username}:${password}`)));
    const headers = new HttpHeaders({ Authorization: `Basic ${token}` });
    return this.http.get<CurrentUser>('/api/auth/me', { headers }).pipe(
      tap((user) => {
        const session = { token, user };
        this.session.set(session);
        try {
          sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session));
        } catch {
          /* stockage indisponible : la session reste en memoire */
        }
      }),
    );
  }

  logout(redirect = true): void {
    this.session.set(null);
    try {
      sessionStorage.removeItem(STORAGE_KEY);
    } catch {
      /* ignore */
    }
    if (redirect) {
      this.router.navigate(['/login']);
    }
  }

  hasAnyRole(...roles: Role[]): boolean {
    const userRoles = this.session()?.user.roles ?? [];
    return roles.some((r) => userRoles.includes(r));
  }
}

function readSession(): StoredSession | null {
  try {
    const raw = sessionStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as StoredSession) : null;
  } catch {
    return null;
  }
}
