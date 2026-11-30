package com.springProject.tarot.dto.review;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ReviewRequest {
    private String fortuneName;
    private Byte rating;
    private String text;
}
