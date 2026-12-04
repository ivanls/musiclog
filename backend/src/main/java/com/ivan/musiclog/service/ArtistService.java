package com.ivan.musiclog.service;

import com.ivan.musiclog.dto.ArtistResponse;
import com.ivan.musiclog.entity.Artist;
import com.ivan.musiclog.repository.ArtistRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArtistService {

    private final ArtistRepository artistRepository;

    public ArtistService(ArtistRepository artistRepository) {
        this.artistRepository = artistRepository;
    }

    public List<ArtistResponse> getAllArtists() {
        return artistRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private ArtistResponse toResponse(Artist artist) {
        return new ArtistResponse(
                artist.getId(),
                artist.getSpotifyArtistId(),
                artist.getName(),
                artist.getImageUrl(),
                artist.getBiography()
        );
    }
}