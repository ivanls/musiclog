import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { switchMap } from 'rxjs';
import { SpotifyService } from '../../core/spotify';
import { SpotifyAlbum, SpotifyArtist } from '../../models/spotify.models';

@Component({
  imports: [RouterLink],
  selector: 'app-artist-detail',
  styleUrl: './artist-detail.css',
  templateUrl: './artist-detail.html',
})
export class ArtistDetail implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly spotify = inject(SpotifyService);

  artist = signal<SpotifyArtist | null>(null);
  albums = signal<SpotifyAlbum[]>([]);
  loading = signal(false);
  error = signal('');

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');

    if (!id) {
      this.error.set('Álbum no válido');
      return;
    }

    this.loading.set(true);
    this.spotify
      .getArtist(id)
      .pipe(
        switchMap((artist) => {
          this.artist.set(artist);
          return this.spotify.getArtistAlbums(id);
        }),
      )
      .subscribe({
        next: (albums) => {
          this.albums.set(albums);
          this.loading.set(false);
        },
        error: (err) => {
          this.error.set(err.error?.message ?? 'No se pudo cargar el artista');
          this.loading.set(false);
        },
      });
  }
}
