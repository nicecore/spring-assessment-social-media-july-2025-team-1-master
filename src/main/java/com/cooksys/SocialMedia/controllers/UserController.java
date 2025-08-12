package com.cooksys.SocialMedia.controllers;


import com.cooksys.SocialMedia.dtos.CredentialsDto;
import com.cooksys.SocialMedia.dtos.TweetResponseDto;
import com.cooksys.SocialMedia.dtos.UserRequestDto;
import com.cooksys.SocialMedia.dtos.UserResponseDto;
import com.cooksys.SocialMedia.entities.User;
import com.cooksys.SocialMedia.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

//    Get all active (non-deleted) users as an array.
    @GetMapping
    public List<UserResponseDto> getAllUsers() {
        return userService.getAllUsers();
    }


//    Get a user by username.
    @GetMapping("/@{username}")
    public UserResponseDto getUserByUsername(@PathVariable String username) {
        return userService.getUserByUsername(username);
    }


//    Create a new user.

    @PostMapping
    public UserResponseDto createUser(@RequestBody UserRequestDto userRequestDto) {
        return userService.createUser(userRequestDto);
    }


//    Update a user given the username. If no such user exists/user is deleted/credentials do not match,
//    an error should be sent in response.
    @PatchMapping("/@{username}")
    public UserResponseDto updateUser(@PathVariable String username, @RequestBody UserRequestDto userRequestDto) {
        return userService.updateUser(username, userRequestDto);
    }


//    Delete user given the username.
    @DeleteMapping("/@{username}")
    public UserResponseDto deleteUser(@PathVariable String username, @RequestBody CredentialsDto credentialsDto) {
        return userService.deleteUser(username, credentialsDto);
    }

//    Follow a user. Subscribes user whose credentials are provided in request body to the user
//    whose username is given in the URL. If already a following relationship b/w users/no such followable
//    user exists(deleted or never created), or credentials do not match an active user, error should be sent.
//    If successful, no data is sent.
    @PostMapping("/@{username}/follow")
    public UserResponseDto followUser(@PathVariable String username, @RequestBody CredentialsDto credentialsDto) {
        return userService.followUser(username, credentialsDto);
    }


    /*
     * Unfollow a user. Unsubscribes user whose credentials are provided by the request body from the user whose
     * username is given in the URL. If no preexisting following relationship b/w two users, no such followable
     * user exists (deleted or never created), or credentials provided do not match an active user in the db,
     * error should be sent as a response. If successful, no data is sent.
     * */
//    QUESTION: Why is it a post request if stuff is being deleted?
    @PostMapping("/@{username}/unfollow")
    public UserResponseDto unfollowUser(@PathVariable String username, @RequestBody CredentialsDto credentialsDto) {
        return userService.unfollowUser(username, credentialsDto);
    }

//    Get all tweets by a user. Retrieves all non-deleted tweets authored by user, including simple tweets, reposts, replies,
//    in reverse-chronological order. If no active user with that username exists (deleted/never created),
//    error should be sent in lieu of response.

    @GetMapping("/@{username}/tweets")
    public List<TweetResponseDto> getAllTweets(@PathVariable String username) {
        return userService.getAllTweets(username);
    }



//    Get a user's feed. Retrieves all non-deleted tweets authored by user and all non-deleted tweets
//    by users the given user is following, including simple tweets, reposts, and replies. Tweets should
//    appear in reverse-chronological order. If no active user with that username exists (deleted/never created),
//    error should be sent in lieu of response.
    @GetMapping("/@{username}/feed")
    public List<TweetResponseDto> getUserFeed(@PathVariable String username) {
        return userService.getUserFeed(username);
    }


//    Get a user's mentions - all non-deleted tweets in which user is mentioned in reverse-chron order. Error
//    should be sent if no active user with username exists. (A user is 'mentioned' if a tweet has content
//    and user's username appears in that content following an @)
    @GetMapping("/@{username}/mentions")
    public List<TweetResponseDto> getUserMentions(@PathVariable String username) {
        return userService.getUserMentions(username);
    }


//    Get a user's followers. Only active users should be included in the response. If no active user with
//    given username exists, send an error.

    @GetMapping("/@{username}/followers")
    public List<UserResponseDto> getUserFollowers(@PathVariable String username) {
        return userService.getUserFollowers(username);
    }


//    Get all users following a user. Only active user and check for errors.
    @GetMapping("/@{username}/following")
    public List<UserResponseDto> getUserFollowedUsers(@PathVariable String username) {
        return userService.getUserFollowedUsers(username);
    }

}
