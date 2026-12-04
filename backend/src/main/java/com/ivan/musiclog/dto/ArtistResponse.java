package com.ivan.musiclog.dto;

public class ArtistResponse {
    private Long id;
    private String spotifyArtistId;
    private String name;
    private String imageUrl;
    private String biography;

    public ArtistResponse() {
    }

    public ArtistResponse(Long id, String spotifyArtistId, String name, String imageUrl, String biography) {
        this.id = id;
        this.spotifyArtistId = spotifyArtistId;
        this.name = name;
        this.imageUrl = imageUrl;
        this.biography = biography;
    }

    public Long getId() { return id; }
    public String getSpotifyArtistId() { return spotifyArtistId; }
    public String getName() { return name; }
    public String getImageUrl() { return imageUrl; }
    public String getBiography() { return biography; }
}
