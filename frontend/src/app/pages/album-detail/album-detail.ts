import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { SpotifyService } from '../../core/spotify';
import { SpotifyAlbum } from '../../models/spotify.models';
import { Auth } from '../../core/auth';
import { AlbumService } from '../../core/albums';
import {
  AlbumReview,
  AlbumUserState,
  CreateAlbumReviewRequest,
  UpdateAlbumReviewRequest,
} from '../../models/album.models';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { ReviewService } from '../../core/reviews';
import { DatePipe } from '@angular/common';

@Component({
  imports: [ReactiveFormsModule, RouterLink, DatePipe],
  selector: 'app-album-detail',
  styleUrl: './album-detail.css',
  templateUrl: './album-detail.html',
})
export class AlbumDetail implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly spotify = inject(SpotifyService);
  readonly auth = inject(Auth);
  private readonly albumService = inject(AlbumService);
  private readonly reviewService = inject(ReviewService);
  private albumId = '';

  album = signal<SpotifyAlbum | null>(null);
  loading = signal(false);
  error = signal('');
  state = signal<AlbumUserState | null>(null);
  editing = signal<number | null>(null);
  ratings = [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10];

  rating = new FormControl<number | null>(null, {
    validators: [Validators.required, Validators.min(0), Validators.max(10)],
  });

  reviewText = new FormControl('', { nonNullable: true });

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      this.error.set('Álbum no válido');
      return;
    }

    this.albumId = id;
    this.loading.set(true);
    this.spotify.getAlbum(id).subscribe({
      next: (album) => {
        this.album.set(album);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.error?.message ?? 'No se pudo cargar el álbum');
        this.loading.set(false);
      },
    });

    if (this.auth.isLoggedIn()) {
      this.loadState();
    }
  }

  private loadState() {
    this.albumService.getState(this.albumId).subscribe({
      next: (userState) => this.state.set(userState),
      error: () => this.state.set(null),
    });
  }

  markAsListened() {
    this.albumService.markAsListened(this.albumId).subscribe({
      next: () => this.loadState(),
      error: (err) => this.error.set(err.error?.message ?? 'No se pudo marcar el álbum'),
    });
  }

  unlisten() {
    this.albumService.unlisten(this.albumId).subscribe({
      next: () => this.loadState(),
      error: (err) => this.error.set(err.error?.message ?? 'No se pudo quitar el álbum'),
    });
  }

  deleteReview(reviewId: number) {
    this.reviewService.deleteReview(reviewId).subscribe({
      next: () => this.loadState(),
      error: (err) => this.error.set(err.error?.message ?? 'No se pudo borrar la review'),
    });
  }

  submitReview() {
    const rating = this.rating.value;

    if (rating === null || this.rating.invalid) {
      this.rating.markAsTouched();
      return;
    }

    const reviewText = this.reviewText.value.trim() || null;
    const editingId = this.editing();

    if (editingId !== null) {
      const request: UpdateAlbumReviewRequest = { rating, reviewText };
      this.reviewService.updateReview(editingId, request).subscribe({
        next: () => this.finishReview(),
        error: (err) => this.error.set(err.error?.message ?? 'No se pudo actualizar la review'),
      });
      return;
    }

    const request: CreateAlbumReviewRequest = {
      spotifyAlbumId: this.albumId,
      rating,
      reviewText,
    };

    this.reviewService.create(request).subscribe({
      next: () => this.finishReview(),
      error: (err) => this.error.set(err.error?.message ?? 'No se pudo publicar la review'),
    });
  }

  private finishReview() {
    this.editing.set(null);
    this.rating.reset(null);
    this.reviewText.reset('');
    this.loadState();
  }

  startEdit(review: AlbumReview) {
    this.editing.set(review.id);
    this.rating.setValue(review.rating);
    this.reviewText.setValue(review.reviewText ?? '');
  }

  cancelEdit() {
    this.editing.set(null);
    this.rating.reset(null);
    this.reviewText.reset('');
  }
}
