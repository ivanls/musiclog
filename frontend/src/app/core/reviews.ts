import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import {
  AlbumReview,
  CreateAlbumReviewRequest,
  TopAlbums,
  UpdateAlbumReviewRequest,
} from '../models/album.models';
import { Page } from '../models/page.models';

@Injectable({ providedIn: 'root' })
export class ReviewService {
  private readonly http = inject(HttpClient);

  create(request: CreateAlbumReviewRequest) {
    return this.http.post<AlbumReview>('/api/reviews', request);
  }

  deleteReview(reviewId: number) {
    return this.http.delete<void>(`/api/reviews/${reviewId}`);
  }

  updateReview(reviewId: number, request: UpdateAlbumReviewRequest) {
    return this.http.patch<AlbumReview>(`/api/reviews/${reviewId}`, request);
  }

  getMine(page = 0, size = 20) {
    return this.http.get<Page<AlbumReview>>('/api/reviews/me', {
      params: { page, size },
    });
  }

  getByAlbum(spotifyAlbumId: string) {
    return this.http.get<AlbumReview[]>(`/api/reviews/album/${spotifyAlbumId}`);
  }

  getRecent(size = 4) {
    return this.http.get<AlbumReview[]>('/api/reviews/recent', { params: { size } });
  }

  getTopAlbums(size= 5) {
    return this.http.get<TopAlbums[]>('/api/reviews/topAlbums', { params: { size } });
  } 
}
