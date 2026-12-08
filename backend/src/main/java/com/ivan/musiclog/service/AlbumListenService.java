package com.ivan.musiclog.service;

import com.ivan.musiclog.dto.AlbumListenResponse;
import com.ivan.musiclog.entity.Album;
import com.ivan.musiclog.entity.AlbumListen;
import com.ivan.musiclog.entity.User;
import com.ivan.musiclog.exception.AlbumListenNotFoundException;
import com.ivan.musiclog.repository.AlbumListenRepository;
import com.ivan.musiclog.repository.AlbumReviewRepository;
import com.ivan.musiclog.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AlbumListenService {
    private final AlbumListenRepository albumListenRepository;
    private final AlbumReviewRepository albumReviewRepository;
    private final UserRepository userRepository;
    private final AlbumService albumService;

    public AlbumListenService(AlbumListenRepository albumListenRepository, AlbumReviewRepository albumReviewRepository, UserRepository userRepository, AlbumService albumService) {
        this.albumListenRepository = albumListenRepository;
        this.albumReviewRepository = albumReviewRepository;
        this.userRepository = userRepository;
        this.albumService = albumService;
    }

    @Transactional
    public AlbumListenResponse setAsListened(String spotifyAlbumId) {

        String contextName = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByUsername(contextName)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        Album album = albumService.findOrCreateAlbum(spotifyAlbumId);
        Optional<AlbumListen> albumListen = albumListenRepository.findByUser_IdAndAlbum_SpotifyAlbumId(user.getId(), spotifyAlbumId);

        AlbumListen listen;
        if (albumListen.isPresent()) {
            listen = albumListen.get();
        } else {
            listen = new AlbumListen();
            listen.setUser(user);
            listen.setAlbum(album);
        }
        listen.setListened(true);
        listen.setListenedAt(LocalDateTime.now());

        AlbumListen savedListen = albumListenRepository.save(listen);

        return toResponse(savedListen);
    }

    public AlbumListenResponse unlisten(String spotifyAlbumId) {

        String contextName = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByUsername(contextName)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        AlbumListen listen = albumListenRepository
                .findByUser_IdAndAlbum_SpotifyAlbumId(user.getId(), spotifyAlbumId)
                .orElseThrow(() -> new AlbumListenNotFoundException("Album Listen not found"));

        if (albumReviewRepository.existsByAlbumListen_Id(listen.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No puedes desmarcar como escuchado un álbum con reseñas. Borra la reseña antes."
            );
        }

        listen.setListened(false);
        AlbumListen savedListen = albumListenRepository.save(listen);

        return toResponse(savedListen);
    }


    public Page<AlbumListenResponse> getMyListens(Pageable pageable) {
        String contextName = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByUsername(contextName)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        return albumListenRepository.findByUser_IdAndListened(user.getId(), true, pageable)
                .map(this::toResponse);
    }


    public com.ivan.musiclog.dto.AlbumUserStateResponse getListenBySpotifyAlbumId(String spotifyAlbumId) {
        // Convenient for UI: returns 200 with empty state instead of 404.
        return getMyAlbumState(spotifyAlbumId);
    }

    public com.ivan.musiclog.dto.AlbumUserStateResponse getMyAlbumState(String spotifyAlbumId) {
        String contextName = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByUsername(contextName)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        Optional<AlbumListen> albumListenOpt = albumListenRepository
                .findByUser_IdAndAlbum_SpotifyAlbumId(user.getId(), spotifyAlbumId);

        AlbumListenResponse listenResponse = albumListenOpt.map(this::toResponse).orElse(null);
        boolean listened = albumListenOpt.map(AlbumListen::isListened).orElse(false);

        com.ivan.musiclog.dto.AlbumReviewResponse reviewResponse = albumReviewRepository
                .findTopByAlbumListen_User_IdAndAlbumListen_Album_SpotifyAlbumIdOrderByCreatedAtDesc(user.getId(), spotifyAlbumId)
                .map(this::toReviewResponse)
                .orElse(null);

        return new com.ivan.musiclog.dto.AlbumUserStateResponse(spotifyAlbumId, listened, listenResponse, reviewResponse);
    }

    private AlbumListenResponse toResponse(AlbumListen albumListen) {
        return new AlbumListenResponse(
                albumListen.getId(),
                albumListen.getAlbum().getSpotifyAlbumId(),
                albumListen.getAlbum().getName(),
                albumListen.getAlbum().getArtist().getName(),
                albumListen.getAlbum().getImageUrl(),
                albumListen.isListened(),
                albumListen.getListenedAt()
        );
    }

    private com.ivan.musiclog.dto.AlbumReviewResponse toReviewResponse(com.ivan.musiclog.entity.AlbumReview review) {
        AlbumListen listen = review.getAlbumListen();
        Album album = listen.getAlbum();
        return new com.ivan.musiclog.dto.AlbumReviewResponse(
                review.getId(),
                listen.getUser().getUsername(),
                album.getSpotifyAlbumId(),
                listen.isListened(),
                review.getRating(),
                review.getReviewText(),
                review.getCreatedAt(),
                review.getUpdatedAt(),
                listen.getListenedAt(),
                album.getName(),
                album.getArtist().getName(),
                album.getImageUrl()
        );
    }

}
