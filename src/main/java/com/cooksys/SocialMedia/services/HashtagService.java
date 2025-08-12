package com.cooksys.SocialMedia.services;

import java.util.List;

import com.cooksys.SocialMedia.dtos.HashtagDto;
import com.cooksys.SocialMedia.dtos.TweetResponseDto;

public interface HashtagService {

    List<HashtagDto> getAllHashtags();
    
    List<TweetResponseDto> getHashtagByLabel(String label);
}
