package com.ivan.musiclog;

import com.ivan.musiclog.dto.AlbumListenResponse;
import com.ivan.musiclog.dto.AlbumUserStateResponse;
import com.ivan.musiclog.entity.Album;
import com.ivan.musiclog.entity.AlbumListen;
import com.ivan.musiclog.entity.AlbumReview;
import com.ivan.musiclog.entity.Artist;
import com.ivan.musiclog.entity.User;
import com.ivan.musiclog.exception.AlbumListenNotFoundException;
import com.ivan.musiclog.repository.AlbumListenRepository;
import com.ivan.musiclog.repository.AlbumReviewRepository;
import com.ivan.musiclog.repository.UserRepository;
import com.ivan.musiclog.service.AlbumListenService;
import com.ivan.musiclog.service.AlbumService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AlbumListenServiceTest {

    @Mock
    private AlbumListenRepository albumListenRepository;

    @Mock
    private AlbumReviewRepository albumReviewRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AlbumService albumService;

    @InjectMocks
    private AlbumListenService albumListenService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void setUpSecurityContext(){
        User user = new User();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("ivan", "password")
        );
    }

    //Cuando el albúm no existe
    @Test
    void setAsListenedNotExists() {
        setUpSecurityContext();

        // Usuario autenticado
        User user = new User();
        user.setId(1L);
        user.setUsername("ivan");

        when(userRepository.findByUsername("ivan"))
                .thenReturn(Optional.of(user));

        // Artista y álbum
        Artist artist = new Artist();
        artist.setName("Pink Floyd");

        Album album = new Album();
        album.setSpotifyAlbumId("123");
        album.setName("The Dark Side of the Moon");
        album.setArtist(artist);

        when(albumService.findOrCreateAlbum("123"))
                .thenReturn(album);

        // No existe un registro previo
        when(albumListenRepository
                .findByUser_IdAndAlbum_SpotifyAlbumId(1L, "123"))
                .thenReturn(Optional.empty());

        // Configuramos el guardado
        when(albumListenRepository.save(any(AlbumListen.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Ejecutamos el método
        AlbumListenResponse response =
                albumListenService.setAsListened("123");

        // Comprobamos el resultado
        assertNotNull(response);
        assertEquals("123", response.getSpotifyAlbumId());
        assertTrue(response.isListened());

        // Comprobamos que se ha guardado
        verify(albumListenRepository, times(1))
                .save(any(AlbumListen.class));
    }

    //Cuando el albúm existe
    @Test
    void setAsListenedExists() {
        setUpSecurityContext();

        // Usuario autenticado
        User user = new User();
        user.setId(1L);
        user.setUsername("ivan");

        when(userRepository.findByUsername("ivan"))
                .thenReturn(Optional.of(user));

        // Artista y álbum
        Artist artist = new Artist();
        artist.setName("Pink Floyd");

        Album album = new Album();
        album.setSpotifyAlbumId("123");
        album.setName("The Dark Side of the Moon");
        album.setArtist(artist);

        AlbumListen albumListen = new AlbumListen();
        albumListen.setListened(true);
        albumListen.setListenedAt(LocalDateTime.now());
        albumListen.setAlbum(album);
        albumListen.setUser(user);


        when(albumService.findOrCreateAlbum("123"))
                .thenReturn(album);

        // Existe un registro previo
        when(albumListenRepository
                .findByUser_IdAndAlbum_SpotifyAlbumId(1L, "123"))
                .thenReturn(Optional.of(albumListen));

        // Configuramos el guardado
        when(albumListenRepository.save(any(AlbumListen.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Ejecutamos el método
        AlbumListenResponse response =
                albumListenService.setAsListened("123");

        // Comprobamos el resultado
        assertNotNull(response);
        assertEquals("123", response.getSpotifyAlbumId());
        assertTrue(response.isListened());

        // Comprobamos que se ha guardado
        verify(albumListenRepository, times(1))
                .save(any(AlbumListen.class));
    }

    @Test
    void unlistenExists(){
        setUpSecurityContext();

        // Usuario autenticado
        User user = new User();
        user.setId(1L);
        user.setUsername("ivan");

        when(userRepository.findByUsername("ivan"))
                .thenReturn(Optional.of(user));

        // Artista y álbum
        Artist artist = new Artist();
        artist.setName("Pink Floyd");

        Album album = new Album();
        album.setSpotifyAlbumId("123");
        album.setName("The Dark Side of the Moon");
        album.setArtist(artist);

        AlbumListen albumListen = new AlbumListen();
        albumListen.setListened(true);
        albumListen.setAlbum(album);
        albumListen.setUser(user);

        // Existe un registro previo
        when(albumListenRepository
                .findByUser_IdAndAlbum_SpotifyAlbumId(1L, "123"))
                .thenReturn(Optional.of(albumListen));

        when(albumReviewRepository.existsByAlbumListen_Id(any()))
                .thenReturn(false);

        // Configuramos el guardado
        when(albumListenRepository.save(any(AlbumListen.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Ejecutamos el método
        AlbumListenResponse response =
                albumListenService.unlisten("123");

        // Comprobamos el resultado
        assertNotNull(response);
        assertEquals("123", response.getSpotifyAlbumId());
        assertFalse(response.isListened());

        // Comprobamos que se ha guardado
        verify(albumListenRepository, times(1))
                .save(any(AlbumListen.class));
    }


    @Test
    void unlistenNotExists() {
        setUpSecurityContext();

        // Usuario autenticado
        User user = new User();
        user.setId(1L);
        user.setUsername("ivan");

        when(userRepository.findByUsername("ivan"))
                .thenReturn(Optional.of(user));

        // No existe un registro previo
        when(albumListenRepository
                .findByUser_IdAndAlbum_SpotifyAlbumId(1L, "123"))
                .thenReturn(Optional.empty());

        // Ejecutamos y comprobamos que lanza la excepción
        assertThrows(AlbumListenNotFoundException.class,
                () -> albumListenService.unlisten("123"));

        // Comprobamos que no se ha guardado nada
        verify(albumListenRepository, never())
                .save(any(AlbumListen.class));
    }

    @Test
    void getMyAlbumState_shouldReturnAllUserReviewsForAlbum() {
        setUpSecurityContext();

        User user = new User();
        user.setId(1L);
        user.setUsername("ivan");

        when(userRepository.findByUsername("ivan"))
                .thenReturn(Optional.of(user));

        Artist artist = new Artist();
        artist.setName("Pink Floyd");

        Album album = new Album();
        album.setSpotifyAlbumId("123");
        album.setName("The Dark Side of the Moon");
        album.setArtist(artist);

        AlbumListen listen = new AlbumListen();
        listen.setId(10L);
        listen.setListened(true);
        listen.setAlbum(album);
        listen.setUser(user);

        when(albumListenRepository
                .findByUser_IdAndAlbum_SpotifyAlbumId(1L, "123"))
                .thenReturn(Optional.of(listen));

        AlbumReview olderReview = new AlbumReview();
        olderReview.setId(1L);
        olderReview.setAlbumListen(listen);
        olderReview.setRating(6);
        olderReview.setReviewText("Primera opinión");

        AlbumReview newerReview = new AlbumReview();
        newerReview.setId(2L);
        newerReview.setAlbumListen(listen);
        newerReview.setRating(9);
        newerReview.setReviewText("Segunda opinión");

        when(albumReviewRepository
                .findByAlbumListen_User_IdAndAlbumListen_Album_SpotifyAlbumIdOrderByCreatedAtDesc(1L, "123"))
                .thenReturn(List.of(newerReview, olderReview));

        AlbumUserStateResponse response = albumListenService.getMyAlbumState("123");

        assertNotNull(response);
        assertEquals("123", response.getSpotifyAlbumId());
        assertTrue(response.isListened());
        assertEquals(2, response.getReviews().size());
        assertEquals(9, response.getReviews().get(0).getRating());
        assertEquals("Segunda opinión", response.getReviews().get(0).getReviewText());
        assertEquals(6, response.getReviews().get(1).getRating());
        assertEquals("Primera opinión", response.getReviews().get(1).getReviewText());
    }

}
