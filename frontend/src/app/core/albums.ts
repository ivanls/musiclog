import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { AlbumListen, AlbumUserState } from '../models/album.models';

@Injectable({ providedIn: 'root' })
export class AlbumService {
  private readonly http = inject(HttpClient);

  getState(spotifyAlbumId: string) {
    return this.http.get<AlbumUserState>(`/api/album-listens/${spotifyAlbumId}/me`);
  }

  markAsListened(spotifyAlbumId: string) {
    return this.http.post<AlbumListen>(`/api/album-listens/${spotifyAlbumId}`, null);
  }

  unlisten(spotifyAlbumId: string) {
    return this.http.patch<AlbumListen>(`/api/album-listens/${spotifyAlbumId}/unlisten`, null);
  }
}
