import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { Auth } from './auth';
import { authGuard } from './auth-guard';

describe('authGuard', () => {
  let loggedIn: boolean;
  let router: { createUrlTree: ReturnType<typeof vi.fn> };

  beforeEach(() => {
    loggedIn = false;

    const auth = {
      isLoggedIn: () => loggedIn,
    };

    router = {
      createUrlTree: vi.fn().mockReturnValue('URL_TREE'),
    };

    TestBed.configureTestingModule({
      providers: [
        { provide: Auth, useValue: auth },
        { provide: Router, useValue: router },
      ],
    });
  });

  it('deja pasar si hay sesión', () => {
    loggedIn = true;

    const result = TestBed.runInInjectionContext(() =>
      authGuard({} as any, {} as any),
    );

    expect(result).toBe(true);
  });

  it('redirige a /login si no hay sesión', () => {
    const result = TestBed.runInInjectionContext(() =>
      authGuard({} as any, {} as any),
    );

    expect(router.createUrlTree).toHaveBeenCalledWith(['/login']);
    expect(result).toBe('URL_TREE');
  });
});
