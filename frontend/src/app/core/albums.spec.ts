import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { AlbumService } from './albums';

describe('AlbumService', () => {
  let service: AlbumService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AlbumService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('getMine pide la página indicada a /api/album-listens/me', () => {
    service.getMine(1, 10).subscribe();

    const req = http.expectOne('/api/album-listens/me?page=1&size=10');
    expect(req.request.method).toBe('GET');
    req.flush({ content: [], number: 1, size: 10, totalElements: 0, totalPages: 0 });
  });
});
