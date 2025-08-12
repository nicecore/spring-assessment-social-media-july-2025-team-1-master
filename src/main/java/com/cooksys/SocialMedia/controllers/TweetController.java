/*
This is the controller class for Tweets! It is fully implemented and DONE!
 */

package com.cooksys.SocialMedia.controllers;

import com.cooksys.SocialMedia.dtos.ContextDto;
import com.cooksys.SocialMedia.dtos.CredentialsDto;
import com.cooksys.SocialMedia.dtos.HashtagDto;
import com.cooksys.SocialMedia.dtos.TweetRequestDto;
import com.cooksys.SocialMedia.dtos.TweetResponseDto;
import com.cooksys.SocialMedia.dtos.UserResponseDto;
import com.cooksys.SocialMedia.services.TweetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tweets")
public class TweetController {

    private final TweetService tweetService;

    @GetMapping
    public List<TweetResponseDto> getAllTweets() {
        return tweetService.getAllTweets();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TweetResponseDto createTweet(@RequestBody TweetRequestDto tweetRequestDto) {
        return tweetService.createTweet(tweetRequestDto);
    }

    @GetMapping("/{id}")
    public TweetResponseDto getTweetById(@PathVariable Long id) {
        return tweetService.getTweetById(id);
    }

    @DeleteMapping("/{id}")
    public TweetResponseDto deleteTweetById(@PathVariable Long id, @RequestBody CredentialsDto credentialsDto) {
        return tweetService.deleteTweet(id, credentialsDto);
    }

    @PostMapping("/{id}/like")
    public TweetResponseDto likeTweet(@PathVariable Long id, @RequestBody CredentialsDto credentialsDto) {
        return tweetService.likeTweet(id, credentialsDto);
    }

    @PostMapping("/{id}/reply")
    public TweetResponseDto replyToTweet(@PathVariable Long id, @RequestBody TweetRequestDto tweetRequestDto) {
        return tweetService.replyToTweet(id, tweetRequestDto);
    }

    @PostMapping("/{id}/repost")
    public TweetResponseDto repostTweet(@PathVariable Long id, @RequestBody CredentialsDto credentialsDto) {
        return tweetService.repostTweet(id, credentialsDto);
    }

    @GetMapping("/{id}/tags")
    public List<HashtagDto> getTweetsByHashtags(@PathVariable Long id) {
        return tweetService.getTweetsByHashtags(id);
    }

    @GetMapping("/{id}/likes")
    public List<UserResponseDto> getTweetsByLikes(@PathVariable Long id) {
        return tweetService.getTweetsByLikes(id);
    }

    @GetMapping("/{id}/context")
    public ContextDto getTweetsByContext(@PathVariable Long id) {
        return tweetService.getTweetsByContext(id);
    }

    @GetMapping("/{id}/replies")
    public List<TweetResponseDto> getRepliesToTweetById(@PathVariable Long id) {
        return tweetService.getRepliesToTweetById(id);
    }

    @GetMapping("/{id}/reposts")
    public List<TweetResponseDto> getRepostsToTweetById(@PathVariable Long id) {
        return tweetService.getRepostsToTweetById(id);
    }

    @GetMapping("/{id}/mentions")
    public List<UserResponseDto> getMentionsToTweetById(@PathVariable Long id) {
        return tweetService.getUsersMentioned(id);
    }
}
