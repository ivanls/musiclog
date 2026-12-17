import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { AlbumListen } from '../../models/album.models';
import { AlbumService } from '../../core/albums';

@Component({
  imports: [RouterLink, DatePipe],
  selector: 'app-my-listens',
  styleUrl: './my-listens.css',
  templateUrl: './my-listens.html',
})
export class MyListens implements OnInit {
  private readonly albumService = inject(AlbumService);

  listens = signal<AlbumListen[]>([]);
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

    this.albumService.getMine(page).subscribe({
      next: (data) => {
        this.listens.set(data.content);
        this.page.set(data.number);
        this.totalPages.set(data.totalPages);
        this.totalElements.set(data.totalElements);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.error?.message ?? 'No se pudieron cargar tus escuchados');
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
