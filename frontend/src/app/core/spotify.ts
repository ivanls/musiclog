import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { SpotifyAlbum, SpotifySearch, SpotifyArtist } from '../models/spotify.models';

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

  getArtist(id: string) {
    return this.http.get<SpotifyArtist>(`/api/spotify/artists/${id}`);
  }

  getArtistAlbums(id: string) {
    return this.http.get<SpotifyAlbum[]>(`/api/spotify/artists/${id}/albums`);
  }
}
