import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { ReviewService } from './reviews';
import { CreateAlbumReviewRequest } from '../models/album.models';

describe('ReviewService', () => {
  let service: ReviewService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(ReviewService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('getMine pide la página indicada a /api/reviews/me', () => {
    service.getMine(2, 10).subscribe();

    const req = http.expectOne('/api/reviews/me?page=2&size=10');

    expect(req.request.method).toBe('GET');

    req.flush({
      content: [],
      totalElements: 0,
      totalPages: 0,
      number: 2,
      size: 10,
      first: false,
      last: true,
    });
  });

  it('create hace POST a /api/reviews con el body', () => {
    const request: CreateAlbumReviewRequest = {
      spotifyAlbumId: 'abc',
      rating: 9,
      reviewText: 'Buen disco',
    };

    service.create(request).subscribe();

    const req = http.expectOne('/api/reviews');

    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(request);

    req.flush({ id: 1, rating: 9 });
  });

  it('deleteReview hace DELETE a /api/reviews/:id', () => {
    service.deleteReview(5).subscribe();

    const req = http.expectOne('/api/reviews/5');

    expect(req.request.method).toBe('DELETE');
    expect(req.request.body).toBeNull();

    req.flush(null);
  });

  it('getByAlbum pide las reseñas públicas de un álbum', () => {
    service.getByAlbum('abc').subscribe();

    const req = http.expectOne('/api/reviews/album/abc');

    expect(req.request.method).toBe('GET');

    req.flush([]);
  });

  it('getRecent pide las ultimas reseñas de la comunidad', () => {
    service.getRecent(4).subscribe();

    const req = http.expectOne('/api/reviews/recent?size=4');

    expect(req.request.method).toBe('GET');

    req.flush([]);
  });
});
