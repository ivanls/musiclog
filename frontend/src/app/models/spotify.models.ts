export interface SpotifyAlbum {
  id: string;
  name: string;
  artistName: string;
  imageUrl: string | null;
  spotifyUrl: string | null;
  artistId: string;
}

export interface SpotifyArtist {
  id: string;
  name: string;
  imageUrl: string | null;
  spotifyUrl: string | null;
}

export interface SpotifyTrack {
  id: string;
  name: string;
  artistName: string;
  albumName: string;
  durationMs: number;
  imageUrl: string | null;
  spotifyUrl: string | null;
}

export interface SpotifySearch {
  albums: SpotifyAlbum[];
  artists: SpotifyArtist[];
  tracks: SpotifyTrack[];
}
