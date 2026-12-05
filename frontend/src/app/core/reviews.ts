import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { AlbumReview, CreateAlbumReviewRequest } from '../models/album.models';

@Injectable({ providedIn: 'root' })
export class ReviewService {
  private readonly http = inject(HttpClient);

  create(request: CreateAlbumReviewRequest) {
    return this.http.post<AlbumReview>('/api/reviews', request);
  }

  deleteReview(reviewId: number) {
    return this.http.delete<void>(`/api/reviews/${reviewId}`);
  }
}
