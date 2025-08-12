package com.cooksys.SocialMedia.services;

import java.util.List;

import com.cooksys.SocialMedia.dtos.CredentialsDto;
import com.cooksys.SocialMedia.dtos.TweetResponseDto;
import com.cooksys.SocialMedia.dtos.UserRequestDto;
import com.cooksys.SocialMedia.dtos.UserResponseDto;

public interface UserService {
    List<UserResponseDto> getAllUsers();
    UserResponseDto getUserByUsername(String username);
    UserResponseDto createUser(UserRequestDto userRequestDto);
    UserResponseDto updateUser(String username, UserRequestDto userRequestDto);
    UserResponseDto deleteUser(String username, CredentialsDto credentialsDto);
    UserResponseDto followUser(String username, CredentialsDto credentialsDto);
    UserResponseDto unfollowUser(String username, CredentialsDto credentialsDto);
    List<TweetResponseDto> getAllTweets(String username);
    List<TweetResponseDto> getUserFeed(String username);
    List<TweetResponseDto> getUserMentions(String username);
    List<UserResponseDto> getUserFollowers(String username);
    List<UserResponseDto> getUserFollowedUsers(String username);
//    Validations
    boolean validateUserExists(String username);
    boolean validateUsernameAvailable(String username);

}
