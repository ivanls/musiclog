package com.ivan.musiclog.repository;

import com.ivan.musiclog.entity.AlbumListen;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AlbumListenRepository extends JpaRepository <AlbumListen, Long> {

    Optional<AlbumListen> findByUser_IdAndAlbum_SpotifyAlbumId(Long userId, String spotifyAlbumId);

    Page<AlbumListen> findByUser_IdAndListened(Long userId, boolean listened, Pageable pageable);

    @Modifying
    @Query("delete from AlbumListen l where l.user.id = :userId")
    int deleteByUserId(@Param("userId") Long userId);

}