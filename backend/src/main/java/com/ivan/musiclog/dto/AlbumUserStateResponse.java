package com.ivan.musiclog.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlbumUserStateResponse {
    private String spotifyAlbumId;
    private boolean listened;
    private AlbumListenResponse listen;
    private AlbumReviewResponse review;
}
