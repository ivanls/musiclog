import { Component, inject, OnInit, signal } from '@angular/core';
import { ReviewService } from '../../core/reviews';
import { AlbumReview } from '../../models/album.models';
import { RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';

@Component({
  imports: [RouterLink, DatePipe],
  selector: 'app-my-reviews',
  styleUrl: './my-reviews.css',
  templateUrl: './my-reviews.html',
})
export class MyReviews implements OnInit {
  private readonly reviewService = inject(ReviewService);

  reviews = signal<AlbumReview[]>([]);
  page = signal(0);
  totalPages = signal(0);
  totalElements = signal(0);
  loading = signal(false);
  error = signal('');

  ngOnInit() {
    this.load(0);
  }

  load(page: number) {
    this.loading.set(true);
    this.error.set('');

    this.reviewService.getMine(page).subscribe({
      next: (data) => {
        this.reviews.set(data.content);
        this.page.set(data.number);
        this.totalPages.set(data.totalPages);
        this.totalElements.set(data.totalElements);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.error?.message ?? 'No se pudieron cargar tus reviews');
        this.loading.set(false);
      },
    });
  }

  previousPage() {
    if (this.page() > 0) {
      this.load(this.page() - 1);
    }
  }

  nextPage() {
    if (this.page() + 1 < this.totalPages()) {
      this.load(this.page() + 1);
    }
  }
}
