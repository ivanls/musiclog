package com.ivan.musiclog.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlbumUserStateResponse {
    private String spotifyAlbumId;
    private boolean listened;
    private AlbumListenResponse listen;
    private List<AlbumReviewResponse> reviews;
}
