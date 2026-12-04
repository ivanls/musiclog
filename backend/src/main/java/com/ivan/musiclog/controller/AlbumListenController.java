package com.ivan.musiclog.controller;

import com.ivan.musiclog.dto.AlbumListenResponse;
import com.ivan.musiclog.service.AlbumListenService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/album-listens")
public class AlbumListenController {
    private final AlbumListenService albumListenService;

    public AlbumListenController(AlbumListenService albumListenService) {
        this.albumListenService = albumListenService;
    }

    @PostMapping("/{spotifyAlbumId}")
    public AlbumListenResponse setAlbumAsListened (
            @PathVariable String spotifyAlbumId){
        return albumListenService.setAsListened(spotifyAlbumId);
    }

    @PatchMapping("/{spotifyAlbumId}/unlisten")
    public AlbumListenResponse setAlbumAsUnlistened (
            @PathVariable String spotifyAlbumId){
        return albumListenService.unlisten(spotifyAlbumId);
    }

    @GetMapping("/me")
    public Page<AlbumListenResponse> getMyListens(
            @PageableDefault(size = 20, sort = "listenedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return albumListenService.getMyListens(pageable);
    }

    @GetMapping("/{spotifyAlbumId}")
    public com.ivan.musiclog.dto.AlbumUserStateResponse getListenBySpotifyAlbumId(
            @PathVariable String spotifyAlbumId){
        return albumListenService.getListenBySpotifyAlbumId(spotifyAlbumId);
    }

    @GetMapping("/{spotifyAlbumId}/me")
    public com.ivan.musiclog.dto.AlbumUserStateResponse getMyAlbumState(
            @PathVariable String spotifyAlbumId) {
        return albumListenService.getMyAlbumState(spotifyAlbumId);
    }


}
