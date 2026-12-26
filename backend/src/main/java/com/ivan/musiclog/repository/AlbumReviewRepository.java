package com.ivan.musiclog.repository;

import com.ivan.musiclog.entity.AlbumReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AlbumReviewRepository extends JpaRepository<AlbumReview, Long> {

    boolean existsByAlbumListen_Id(Long albumListenId);

    List<AlbumReview> findByAlbumListen_Album_SpotifyAlbumIdOrderByCreatedAtDesc(String spotifyAlbumId);

    Page<AlbumReview> findByAlbumListen_User_IdAndAlbumListen_Album_SpotifyAlbumIdOrderByCreatedAtDesc(
            Long userId,
            String albumId,
            Pageable pageable
    );

    Page<AlbumReview> findByAlbumListen_User_IdAndAlbumListen_Album_Artist_SpotifyArtistIdOrderByCreatedAtDesc(
            Long userId,
            String artistId,
            Pageable pageable
    );

    Page<AlbumReview> findByAlbumListen_User_IdAndAlbumListen_Album_Artist_SpotifyArtistIdAndAlbumListen_Album_SpotifyAlbumIdOrderByCreatedAtDesc(
            Long userId,
            String artistId,
            String albumId,
            Pageable pageable
    );

    Page<AlbumReview> findByAlbumListen_User_IdOrderByCreatedAtDesc(
            Long userId,
            Pageable pageable
    );

    List<AlbumReview> findByAlbumListen_User_IdAndAlbumListen_Album_SpotifyAlbumIdOrderByCreatedAtDesc(
            Long userId,
            String spotifyAlbumId
    );

    @Modifying
    @Query("delete from AlbumReview r where r.albumListen.user.id = :userId")
    int deleteByUserId(
            @Param("userId") Long userId
    );

    List<AlbumReview> findAllByOrderByCreatedAtDesc(Pageable pageable);
}