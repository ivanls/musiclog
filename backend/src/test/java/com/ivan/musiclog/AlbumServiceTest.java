package com.ivan.musiclog;

import com.ivan.musiclog.dto.SpotifyAlbumResponse;
import com.ivan.musiclog.dto.SpotifyArtistResponse;
import com.ivan.musiclog.entity.Album;
import com.ivan.musiclog.entity.Artist;
import com.ivan.musiclog.repository.AlbumRepository;
import com.ivan.musiclog.repository.ArtistRepository;
import com.ivan.musiclog.service.AlbumService;
import com.ivan.musiclog.service.SpotifyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlbumServiceTest {

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private SpotifyService spotifyService;

    @InjectMocks
    private AlbumService albumService;

    private SpotifyAlbumResponse spotifyAlbum() {
        return new SpotifyAlbumResponse(
                "ALB1",
                "The Dark Side of the Moon",
                "Pink Floyd",
                "http://images/album.jpg",
                "http://open.spotify.com/album/ALB1",
                "ART1"
        );
    }

    @Test
    void findOrCreateAlbumShouldReturnExistingAlbumWithoutCallingSpotify() {

        Album existingAlbum = new Album();
        existingAlbum.setSpotifyAlbumId("ALB1");
        existingAlbum.setName("The Dark Side of the Moon");

        when(albumRepository.findBySpotifyAlbumId("ALB1"))
                .thenReturn(Optional.of(existingAlbum));

        Album result = albumService.findOrCreateAlbum("ALB1");

        assertSame(existingAlbum, result);
        verifyNoInteractions(spotifyService, artistRepository);
        verify(albumRepository, never()).save(any(Album.class));
    }

    @Test
    void findOrCreateAlbumShouldReuseExistingArtist() {

        when(albumRepository.findBySpotifyAlbumId("ALB1"))
                .thenReturn(Optional.empty());
        when(spotifyService.getAlbumById("ALB1")).thenReturn(spotifyAlbum());

        Artist existingArtist = new Artist();
        existingArtist.setSpotifyArtistId("ART1");
        existingArtist.setName("Pink Floyd");

        when(artistRepository.findBySpotifyArtistId("ART1"))
                .thenReturn(Optional.of(existingArtist));
        when(albumRepository.save(any(Album.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Album result = albumService.findOrCreateAlbum("ALB1");

        assertNotNull(result);
        assertEquals("ALB1", result.getSpotifyAlbumId());
        assertEquals("The Dark Side of the Moon", result.getName());
        assertEquals("http://images/album.jpg", result.getImageUrl());
        assertEquals("http://open.spotify.com/album/ALB1", result.getSpotifyUrl());
        assertSame(existingArtist, result.getArtist());

        verify(spotifyService, never()).getArtistById(any());
        verify(artistRepository, never()).save(any(Artist.class));
        verify(albumRepository).save(any(Album.class));
    }

    @Test
    void findOrCreateAlbumShouldCreateArtistWhenItDoesNotExist() {

        when(albumRepository.findBySpotifyAlbumId("ALB1"))
                .thenReturn(Optional.empty());
        when(spotifyService.getAlbumById("ALB1")).thenReturn(spotifyAlbum());
        when(artistRepository.findBySpotifyArtistId("ART1"))
                .thenReturn(Optional.empty());
        when(spotifyService.getArtistById("ART1")).thenReturn(
                new SpotifyArtistResponse(
                        "ART1",
                        "Pink Floyd",
                        "http://images/artist.jpg",
                        "http://open.spotify.com/artist/ART1"
                )
        );
        when(artistRepository.save(any(Artist.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(albumRepository.save(any(Album.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Album result = albumService.findOrCreateAlbum("ALB1");

        ArgumentCaptor<Artist> artistCaptor = ArgumentCaptor.forClass(Artist.class);
        verify(artistRepository).save(artistCaptor.capture());

        Artist savedArtist = artistCaptor.getValue();
        assertEquals("ART1", savedArtist.getSpotifyArtistId());
        assertEquals("Pink Floyd", savedArtist.getName());
        assertEquals("http://images/artist.jpg", savedArtist.getImageUrl());

        assertSame(savedArtist, result.getArtist());
        verify(spotifyService).getArtistById("ART1");
    }
}
