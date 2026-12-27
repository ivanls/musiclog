import { Component, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { catchError, debounceTime, distinctUntilChanged, of, switchMap } from 'rxjs';
import { SpotifyService } from '../../core/spotify';
import { SpotifySearch } from '../../models/spotify.models';
import { RouterLink } from '@angular/router';
import { ReviewService } from '../../core/reviews';
import { AlbumReview, TopAlbums } from '../../models/album.models';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {
  private readonly spotify = inject(SpotifyService);
  private readonly reviewService = inject(ReviewService);

  readonly query = new FormControl('', { nonNullable: true });
  results = signal<SpotifySearch | null>(null);
  loading = signal(false);
  error = signal('');
  recentReviews = signal<AlbumReview[]>([]);
  topAlbums = signal<TopAlbums[]>([]);

  constructor() {
    this.reviewService.getRecent().subscribe({
      next: (reviews) => this.recentReviews.set(reviews),
      error: () => {},
    });

    this.reviewService.getTopAlbums().subscribe({
      next: (reviews) => this.topAlbums.set(reviews),
      error: () => {},
    }); 

    this.query.valueChanges
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        switchMap((value) => {
          const q = value.trim();

          if (!q) {
            this.results.set(null);
            return of(null);
          }

          this.loading.set(true);
          this.error.set('');

          return this.spotify.search(q).pipe(
            catchError((err) => {
              this.error.set(err.error?.message ?? 'Error al buscar en Spotify');
              return of(null);
            }),
          );
        }),
      )
      .subscribe((res) => {
        this.loading.set(false);
        if (res) {
          this.results.set(res);
        }
      });
  }
}
