package com.ivan.musiclog.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TopAlbumsResponse {
    private String spotifyAlbumId;
    private String albumName;
    private String imageUrl;
    private String artistName;
    private double averageRating;
    private long userCount;

    public TopAlbumsResponse(String spotifyAlbumId, String albumName, String imageUrl, String artistName, double averageRating, long userCount) {
        this.spotifyAlbumId = spotifyAlbumId;
        this.albumName = albumName;
        this.imageUrl = imageUrl;
        this.artistName = artistName;
        this.averageRating = averageRating;
        this.userCount = userCount;
    }

    public TopAlbumsResponse() {
    }
}
