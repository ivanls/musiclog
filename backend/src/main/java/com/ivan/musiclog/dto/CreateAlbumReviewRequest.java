
package com.ivan.musiclog.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateAlbumReviewRequest {

    @NotBlank
    @Size(max = 64)
    private String spotifyAlbumId;

    @Min(0)
    @Max(10)
    private Integer rating;

    @Size(max = 2000, message = "Review text must be 2000 characters or fewer")
    private String reviewText;
}
