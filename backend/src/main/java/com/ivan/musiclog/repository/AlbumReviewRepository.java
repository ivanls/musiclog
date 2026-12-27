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

    interface TopAlbumsProjection {
        String getSpotifyAlbumId();
        String getAlbumName();
        String getImageUrl();
        String getArtistName();
        double getAverageRating();
        long getUserCount();
    }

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

    @Query(value = """
SELECT
            spotifyAlbumId,
            albumName,
            imageUrl,
            artistName,
            AVG(rating) AS averageRating,
    COUNT(*) AS userCount
    FROM (
            SELECT
                    r.album_listen_id,
            r.rating,
            r.created_at,
            a.spotify_album_id AS spotifyAlbumId,
            a.name AS albumName,
            a.image_url AS imageUrl,
            ar.name AS artistName,
            ROW_NUMBER() OVER (
    PARTITION BY r.album_listen_id
    ORDER BY r.created_at DESC
            ) AS rn
    FROM album_reviews r
    JOIN album_listens al
    ON al.id = r.album_listen_id
    JOIN albums a
    ON a.id = al.album_id
    JOIN artists ar
    ON ar.id = a.artist_id
    ) AS ranked
    WHERE rn = 1
    GROUP BY
    spotifyAlbumId,
    albumName,
    imageUrl,
    artistName
    ORDER BY
    averageRating DESC,
    userCount DESC
    LIMIT :size
    """, nativeQuery = true)
    List<TopAlbumsProjection> getTopRatedAlbums (@Param("size") int size);
}