package com.cooksys.SocialMedia.mappers;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import com.cooksys.SocialMedia.dtos.TweetRequestDto;
import com.cooksys.SocialMedia.dtos.TweetResponseDto;
import com.cooksys.SocialMedia.entities.Tweet;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class TweetMapper {

    private final UserMapper userMapper;

    public TweetMapper(@Lazy UserMapper userMapper) { // Used lazy annotation for circular dependency issue.
        this.userMapper = userMapper;
    }

    public TweetResponseDto entityToDto(Tweet tweet) {
        if (tweet == null) {
            return null;
        }
        
        TweetResponseDto dto = new TweetResponseDto();
        dto.setId(tweet.getId());
        dto.setContent(tweet.getContent());
        dto.setPosted(tweet.getPosted());
        
        // Map author using UserMapper
        if (tweet.getAuthor() != null) {
            dto.setAuthor(userMapper.entityToDto(tweet.getAuthor()));
        }
        
        // Map inReplyTo if present
        if (tweet.getInReplyTo() != null) {
            dto.setInReplyTo(entityToDto(tweet.getInReplyTo()));
        }
        
        // Map repostOf if present
        if (tweet.getRepostOf() != null) {
            dto.setRepostOf(entityToDto(tweet.getRepostOf()));
        }
        
        return dto;
    }

    public Tweet dtoToEntity(TweetRequestDto tweetRequestDto) {
        if (tweetRequestDto == null) {
            return null;
        }
        
        Tweet tweet = new Tweet();
        tweet.setContent(tweetRequestDto.getContent());
        
        return tweet;
    }

    public List<TweetResponseDto> entitiesToDtos(List<Tweet> tweets) {
        if (tweets == null) {
            return null;
        }
        
        return tweets.stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }
}
