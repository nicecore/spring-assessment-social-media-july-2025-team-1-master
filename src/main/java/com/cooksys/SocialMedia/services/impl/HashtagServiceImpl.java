package com.cooksys.SocialMedia.services.impl;


import com.cooksys.SocialMedia.dtos.HashtagDto;
import com.cooksys.SocialMedia.dtos.TweetResponseDto;
import com.cooksys.SocialMedia.entities.Hashtag;
import com.cooksys.SocialMedia.entities.Tweet;
import com.cooksys.SocialMedia.exceptions.NotFoundException;
import com.cooksys.SocialMedia.mappers.HashtagMapper;
import com.cooksys.SocialMedia.mappers.TweetMapper;
import com.cooksys.SocialMedia.repositories.HashtagRepository;
import com.cooksys.SocialMedia.services.HashtagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HashtagServiceImpl implements HashtagService {

    private final HashtagRepository hashtagRepository;
    private final HashtagMapper hashtagMapper;
    private final TweetMapper tweetMapper;

    @Override
    public List<HashtagDto> getAllHashtags() {
        return hashtagMapper.entitiesToDtos(hashtagRepository.findAll());
     }

    @Override
    public List<TweetResponseDto> getHashtagByLabel(String label) {
        Optional<Hashtag> hashtag = hashtagRepository.findByLabel(label);

        if(!hashtag.isPresent()){
            throw new NotFoundException("Hashtag label could not be found");
        }

        Hashtag tag = hashtag.get();
        List<Tweet> tweets = tag.getTweets();
        for (Tweet tweet : tweets) {
            if(tweet.isDeleted()){
                tweets.remove(tweet);
            }
            String content = tweet.getContent();
            if(!content.contains("#" + label)){
                tweets.remove(tweet);
            }
        }
        
        tweets.sort(Comparator.comparing(Tweet::getPosted).reversed());

        return tweetMapper.entitiesToDtos(tweets);

     }
}
