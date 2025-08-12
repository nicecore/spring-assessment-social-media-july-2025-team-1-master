package com.cooksys.SocialMedia.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TweetRequestDto {
    private String content;

    private Long inReplyTo;

    private Long repostOf;

    private CredentialsDto credentials;
}
