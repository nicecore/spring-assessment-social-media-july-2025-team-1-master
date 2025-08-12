package com.cooksys.SocialMedia.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class TweetResponseDto {
    private Long id;

    private String content;

    private LocalDateTime posted;

    private UserResponseDto author;

    private TweetResponseDto inReplyTo;

    private TweetResponseDto repostOf;
}
