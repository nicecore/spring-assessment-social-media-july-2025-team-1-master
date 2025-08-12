package com.cooksys.SocialMedia.services;

import java.util.List;

import com.cooksys.SocialMedia.dtos.ContextDto;
import com.cooksys.SocialMedia.dtos.CredentialsDto;
import com.cooksys.SocialMedia.dtos.HashtagDto;
import com.cooksys.SocialMedia.dtos.TweetRequestDto;
import com.cooksys.SocialMedia.dtos.TweetResponseDto;
import com.cooksys.SocialMedia.dtos.UserResponseDto;

public interface TweetService {

    List<TweetResponseDto> getAllTweets();

    TweetResponseDto getTweetById(Long id);

    TweetResponseDto likeTweet(Long id, CredentialsDto credentialsDto);

    TweetResponseDto createTweet(TweetRequestDto tweetRequestDto);

    TweetResponseDto deleteTweet(Long id, CredentialsDto credentialsDto);

    TweetResponseDto replyToTweet(Long id, TweetRequestDto tweetRequestDto);

    List<HashtagDto> getTweetsByHashtags(Long id);

    TweetResponseDto repostTweet(Long id, CredentialsDto credentialsDto);

    List<UserResponseDto> getTweetsByLikes(Long id);

    ContextDto getTweetsByContext(Long id);

    List<TweetResponseDto> getRepliesToTweetById(Long id);

    List<TweetResponseDto> getRepostsToTweetById(Long id);

    List<UserResponseDto> getUsersMentioned(Long id);
}
