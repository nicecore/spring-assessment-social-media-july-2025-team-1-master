package com.cooksys.SocialMedia.services.impl;

import com.cooksys.SocialMedia.dtos.CredentialsDto;
import com.cooksys.SocialMedia.dtos.TweetRequestDto;
import com.cooksys.SocialMedia.dtos.TweetResponseDto;
import com.cooksys.SocialMedia.dtos.UserResponseDto;
import com.cooksys.SocialMedia.dtos.HashtagDto;
import com.cooksys.SocialMedia.dtos.ContextDto;
import com.cooksys.SocialMedia.entities.Hashtag;
import com.cooksys.SocialMedia.entities.Tweet;
import com.cooksys.SocialMedia.entities.User;
import com.cooksys.SocialMedia.exceptions.BadRequestException;
import com.cooksys.SocialMedia.exceptions.NotAuthorizedException;
import com.cooksys.SocialMedia.exceptions.NotFoundException;
import com.cooksys.SocialMedia.mappers.TweetMapper;
import com.cooksys.SocialMedia.mappers.UserMapper;
import com.cooksys.SocialMedia.mappers.HashtagMapper;
import com.cooksys.SocialMedia.repositories.HashtagRepository;
import com.cooksys.SocialMedia.repositories.TweetRepository;
import com.cooksys.SocialMedia.repositories.UserRepository;
import com.cooksys.SocialMedia.services.TweetService;
import com.cooksys.SocialMedia.services.ValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TweetServiceImpl implements TweetService {

    private final TweetRepository tweetRepository;
    private final TweetMapper tweetMapper;
    private final UserMapper userMapper;
    private final HashtagMapper hashtagMapper;
    private final UserRepository userRepository;
    private final HashtagRepository hashtagRepository;
    private final ValidationService validationService;

    // When a user gets all tweets that have been made.
    @Override
    public List<TweetResponseDto> getAllTweets() {
        return tweetMapper.entitiesToDtos(tweetRepository.findAllByDeletedFalseOrderByPostedDesc());
    }

    @Override
    public TweetResponseDto getTweetById(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Tweet not found or has been deleted"));
        return tweetMapper.entityToDto(tweet);
    }

    // When a user likes a tweet.
    @Override
    public TweetResponseDto likeTweet(Long id, CredentialsDto credentialsDto) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Tweet not found or has been deleted"));
        
        if (credentialsDto == null || credentialsDto.getUsername() == null || credentialsDto.getPassword() == null) {
            throw new BadRequestException("Missing credentials");
        }
        
        User user = validationService.getUserFromCredentials(credentialsDto)
                .orElseThrow(() -> new NotAuthorizedException("Invalid credentials"));
        
        if (!tweet.getLikes().contains(user)) {
            tweet.getLikes().add(user);
            tweet = tweetRepository.save(tweet);
        }
        
        return tweetMapper.entityToDto(tweet);
    }

    // When a user creates a tweet.
    @Override
    public TweetResponseDto createTweet(TweetRequestDto tweetRequestDto) {
        if (tweetRequestDto == null) {
            throw new BadRequestException("Tweet request cannot be null");
        }
        
        if (tweetRequestDto.getCredentials() == null) {
            throw new BadRequestException("Credentials are required");
        }
        
        if (tweetRequestDto.getCredentials().getUsername() == null || tweetRequestDto.getCredentials().getPassword() == null) {
            throw new BadRequestException("Username and password are required");
        }
        
        // Validate content is not null or empty (unless it's a repost)
        if (tweetRequestDto.getRepostOf() == null && (tweetRequestDto.getContent() == null || tweetRequestDto.getContent().trim().isEmpty())) {
            throw new BadRequestException("Tweet content cannot be empty");
        }
        
        User author = validationService.getUserFromCredentials(tweetRequestDto.getCredentials())
                .orElseThrow(() -> new NotAuthorizedException("Invalid credentials"));
        
        Tweet tweet = tweetMapper.dtoToEntity(tweetRequestDto);
        tweet.setAuthor(author);
        tweet.setPosted(LocalDateTime.now()); // Might need to change to Timestamp later, I jerryrigged a conversion to
        tweet.setDeleted(false);            // timestamp somewhere for it, (I was lazy)


        // Processing Mentions and Hashtags if as long as the tweet is not null.
        if (tweet.getContent() != null) {
            processMentions(tweet);
            processHashtags(tweet);
        }

        if (tweetRequestDto.getInReplyTo() != null) {
            tweetRepository.findByIdAndDeletedFalse(tweetRequestDto.getInReplyTo())
                    .ifPresent(tweet::setInReplyTo);
        }

        if (tweetRequestDto.getRepostOf() != null) {
            tweetRepository.findByIdAndDeletedFalse(tweetRequestDto.getRepostOf())
                    .ifPresent(tweet::setRepostOf);
        }

        tweet = tweetRepository.save(tweet);
        return tweetMapper.entityToDto(tweet);
    }

    // Used to delete a Tweet.
    @Override
    public TweetResponseDto deleteTweet(Long id, CredentialsDto credentialsDto) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Tweet not found or has been deleted"));
        
        if (credentialsDto == null || credentialsDto.getUsername() == null || credentialsDto.getPassword() == null) {
            throw new BadRequestException("Missing credentials");
        }
        
        User user = validationService.getUserFromCredentials(credentialsDto)
                .orElseThrow(() -> new NotAuthorizedException("Invalid credentials"));
        
        if (!tweet.getAuthor().equals(user)) {
            throw new NotAuthorizedException("User is not authorized to delete this tweet");
        }
        
        TweetResponseDto responseDto = tweetMapper.entityToDto(tweet);
        tweet.setDeleted(true);
        tweetRepository.save(tweet);
        return responseDto;
    }

    // Used to Reply to a tweet.
    @Override
    public TweetResponseDto replyToTweet(Long id, TweetRequestDto tweetRequestDto) {
        Tweet originalTweet = tweetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Tweet not found or has been deleted"));
        
        if (tweetRequestDto == null || tweetRequestDto.getCredentials() == null) {
            throw new BadRequestException("Missing credentials");
        }
        
        User author = validationService.getUserFromCredentials(tweetRequestDto.getCredentials())
                .orElseThrow(() -> new NotAuthorizedException("Invalid credentials"));
        
        Tweet replyTweet = tweetMapper.dtoToEntity(tweetRequestDto);
        replyTweet.setAuthor(author);
        replyTweet.setPosted(LocalDateTime.now());
        replyTweet.setDeleted(false);
        replyTweet.setInReplyTo(originalTweet);
        
        // Process mentions and hashtags
        if (replyTweet.getContent() != null) {
            processMentions(replyTweet);
            processHashtags(replyTweet);
        }
        
        replyTweet = tweetRepository.save(replyTweet);
        return tweetMapper.entityToDto(replyTweet);
    }

    // Used to get tweets according to hashtags contained in it.
    @Override
    public List<HashtagDto> getTweetsByHashtags(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Tweet not found or has been deleted"));
        
        return tweet.getHashtags().stream()
                .map(hashtagMapper::entityToDto)
                .collect(Collectors.toList());
    }

    // Used to repost a specific tweet from a user.
    @Override
    public TweetResponseDto repostTweet(Long id, CredentialsDto credentialsDto) {
        Tweet originalTweet = tweetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Tweet not found or has been deleted"));
        
        if (credentialsDto == null) {
            throw new BadRequestException("Missing credentials");
        }
        
        if (credentialsDto.getUsername() == null || credentialsDto.getPassword() == null) {
            throw new BadRequestException("Username and password are required");
        }
        
        User author = validationService.getUserFromCredentials(credentialsDto)
                .orElseThrow(() -> new NotAuthorizedException("Invalid credentials"));
        
        // Create repost tweet with no content
        Tweet repostTweet = new Tweet();
        repostTweet.setAuthor(author);
        repostTweet.setPosted(LocalDateTime.now());
        repostTweet.setDeleted(false);
        repostTweet.setRepostOf(originalTweet);
        repostTweet.setContent(null); // Explicitly set content to null for reposts, there is no new content.
        
        // Initialize collections to prevent any potential issues
        repostTweet.setMentionedUsers(new ArrayList<>());
        repostTweet.setHashtags(new ArrayList<>());
        repostTweet.setLikes(new ArrayList<>());
        
        repostTweet = tweetRepository.save(repostTweet);
        return tweetMapper.entityToDto(repostTweet);
    }

    @Override
    public List<UserResponseDto> getTweetsByLikes(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Tweet not found or has been deleted"));
        
        return tweet.getLikes().stream()
                .filter(user -> !user.isDeleted())
                .map(userMapper::entityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ContextDto getTweetsByContext(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Tweet not found or has been deleted"));
        
        ContextDto contextDto = new ContextDto();
        contextDto.setTarget(tweetMapper.entityToDto(tweet));
        
        // Get tweets that came before (the tweet this one is replying to)
        List<TweetResponseDto> before = new ArrayList<>();
        Tweet current = tweet.getInReplyTo();
        while (current != null && !current.isDeleted()) {
            before.add(0, tweetMapper.entityToDto(current)); // Add to beginning to maintain order
            current = current.getInReplyTo();
        }
        contextDto.setBefore(before);
        
        // Get tweets that came after (tweets that are replies to this tweet)
        List<TweetResponseDto> after = tweetRepository.findByInReplyToAndDeletedFalseOrderByPostedDesc(tweet)
                .stream()
                .map(tweetMapper::entityToDto)
                .collect(Collectors.toList());
        contextDto.setAfter(after);
        
        return contextDto;
    }

    // Get Replies to a tweet according to the Id that was assigned to that specific tweet.
    @Override
    public List<TweetResponseDto> getRepliesToTweetById(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Tweet not found or has been deleted"));
        
        return tweetRepository.findByInReplyToAndDeletedFalseOrderByPostedDesc(tweet)
                .stream()
                .map(tweetMapper::entityToDto)
                .collect(Collectors.toList());
    }


    // Get Replies to a tweet
    @Override
    public List<TweetResponseDto> getRepostsToTweetById(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Tweet not found or has been deleted"));
        
        return tweetRepository.findByRepostOfAndDeletedFalseOrderByPostedDesc(tweet)
                .stream()
                .map(tweetMapper::entityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserResponseDto> getUsersMentioned(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Tweet not found or has been deleted"));
        
        return tweet.getMentionedUsers().stream()
                .filter(user -> !user.isDeleted())
                .map(userMapper::entityToDto)
                .collect(Collectors.toList());
    }

    // This checks to see if any users are mentioned in the content of the tweet and adds the mentioned users to the tweet object.
    private void processMentions(Tweet tweet) {
        String content = tweet.getContent();
        if (content == null || content.isEmpty()) {
            return;
        }
        
        Pattern pattern = Pattern.compile("@(\\w+)");
        Matcher matcher = pattern.matcher(content);
        
        while (matcher.find()) {
            String username = matcher.group(1);
            userRepository.findByCredentials_Username(username)
                    .ifPresent(user -> {
                        if (!tweet.getMentionedUsers().contains(user) && !user.isDeleted()) {
                            tweet.getMentionedUsers().add(user);
                        }
                    });
        }
    }

    // This checks to see if any hashtags are present in the content of the tweet and adds the hashtags to the tweet object.
    private void processHashtags(Tweet tweet) {
        String content = tweet.getContent();
        if (content == null || content.isEmpty()) {
            return;
        }
        
        Pattern pattern = Pattern.compile("#(\\w+)");
        Matcher matcher = pattern.matcher(content);
        
        while (matcher.find()) {
            String label = matcher.group(1);
            // Find existing hashtag or create new one
            Optional<Hashtag> existingHashtag = hashtagRepository.findByLabel(label);
            if (existingHashtag.isPresent()) {
                Hashtag hashtag = existingHashtag.get();
                // Update lastUsed timestamp
                hashtag.setLastUsed(new Timestamp(System.currentTimeMillis()));
                hashtagRepository.save(hashtag);
                // Add to tweet's hashtags if not already present
                if (!tweet.getHashtags().contains(hashtag)) {
                    tweet.getHashtags().add(hashtag);
                }
            } else {
                // Create new hashtag
                Hashtag newHashtag = new Hashtag();
                newHashtag.setLabel(label);
                newHashtag.setFirstUsed(new Timestamp(System.currentTimeMillis()));
                newHashtag.setLastUsed(new Timestamp(System.currentTimeMillis()));
                newHashtag = hashtagRepository.save(newHashtag);
                tweet.getHashtags().add(newHashtag);
            }
        }
    }
}
