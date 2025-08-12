package com.cooksys.SocialMedia.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.List;

@NoArgsConstructor
@Getter
@Setter
public class UserResponseDto {
    private String username;
    private ProfileDto profile;
    private Timestamp joined;
    private List<TweetResponseDto> tweets;

}
