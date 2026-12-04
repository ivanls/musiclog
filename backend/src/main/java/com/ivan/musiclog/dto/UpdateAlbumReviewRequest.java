
package com.ivan.musiclog.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateAlbumReviewRequest {

    @Min(0)
    @Max(10)
    private Integer rating;

    private String reviewText;
}
