export interface AlbumListen {
  id: number;
  spotifyAlbumId: string;
  albumName: string;
  artistName: string;
  imageUrl: string | null;
  listened: boolean;
  listenedAt: string | null;
}

export interface AlbumReview {
  id: number;
  username: string;
  spotifyAlbumId: string;
  listened: boolean;
  rating: number;
  reviewText: string | null;
  createdAt: string | null;
  updatedAt: string | null;
  listenedAt: string | null;
  albumName: string;
  artistName: string;
  imageUrl: string | null;
}

export interface AlbumUserState {
  spotifyAlbumId: string;
  listened: boolean;
  listen: AlbumListen | null;
  reviews: AlbumReview[];
}

export interface CreateAlbumReviewRequest {
  spotifyAlbumId: string;
  rating: number;
  reviewText: string | null;
}

export interface UpdateAlbumReviewRequest {
  rating?: number;
  reviewText?: string | null;
}

export interface TopAlbums {
  spotifyAlbumId: string,
  albumName: string,
  imageUrl: string | null,
  artistName: string,
  averageRating: number,
  userCount: number
} 
