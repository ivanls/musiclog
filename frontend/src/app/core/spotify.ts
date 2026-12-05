import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { SpotifyAlbum, SpotifySearch } from '../models/spotify.models';

@Injectable({ providedIn: 'root' })
export class SpotifyService {
  private readonly http = inject(HttpClient);

  search(query: string) {
    return this.http.get<SpotifySearch>('/api/spotify/search', {
      params: { q: query },
    });
  }

  getAlbum(id: string) {
    return this.http.get<SpotifyAlbum>(`/api/spotify/albums/${id}`);
  }
}
