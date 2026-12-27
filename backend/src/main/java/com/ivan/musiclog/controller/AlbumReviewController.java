package com.ivan.musiclog.controller;

import com.ivan.musiclog.dto.AlbumReviewResponse;
import com.ivan.musiclog.dto.CreateAlbumReviewRequest;
import com.ivan.musiclog.dto.TopAlbumsResponse;
import com.ivan.musiclog.dto.UpdateAlbumReviewRequest;
import com.ivan.musiclog.service.AlbumReviewService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class AlbumReviewController {
    private final AlbumReviewService albumReviewService;

    public AlbumReviewController(AlbumReviewService albumReviewService) {
        this.albumReviewService = albumReviewService;
    }

    @PostMapping
    public AlbumReviewResponse createAlbumReview(
            @Valid @RequestBody CreateAlbumReviewRequest request) {

        return albumReviewService.createAlbumReview(request);
    }

    @PatchMapping("/{reviewId}")
    public AlbumReviewResponse updateAlbumReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody UpdateAlbumReviewRequest request) {

        return albumReviewService.updateAlbumReview(reviewId, request);
    }

    @GetMapping("/{reviewId}")
    public AlbumReviewResponse getReviewById(@PathVariable Long reviewId) {
        return albumReviewService.getReviewById(reviewId);
    }

    @GetMapping("/album/{spotifyAlbumId}")
    public List<AlbumReviewResponse> findBySpotifyAlbumId(@PathVariable String spotifyAlbumId) {
        return albumReviewService.findBySpotifyAlbumId(spotifyAlbumId);
    }

    @GetMapping("/me")
    public Page<AlbumReviewResponse> getMyReviews(@RequestParam(required = false) String albumId,
                                                  @RequestParam(required = false) String artistId,
                                                  @PageableDefault(size = 20) Pageable pageable) {
        return albumReviewService.getMyReviews(albumId, artistId, pageable);
    }

    @DeleteMapping("/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReviewById(@PathVariable Long reviewId) {
        albumReviewService.deleteAlbumReview(reviewId);
    }

    @GetMapping("/recent")
    public List<AlbumReviewResponse> getRecentReviews(@RequestParam(defaultValue = "4") int size){
        return albumReviewService.findRecentReviews(size);
    }

    @GetMapping("/topAlbums")
    public List<TopAlbumsResponse> getTopAlbums (@RequestParam (defaultValue = "5") int size) {
        return albumReviewService.getTopRatedAlbums(size);
    }

}
