package com.cooksys.SocialMedia.services.impl;

import com.cooksys.SocialMedia.dtos.CredentialsDto;
import com.cooksys.SocialMedia.dtos.TweetResponseDto;
import com.cooksys.SocialMedia.dtos.UserRequestDto;
import com.cooksys.SocialMedia.dtos.UserResponseDto;
import com.cooksys.SocialMedia.entities.Tweet;
import com.cooksys.SocialMedia.entities.User;
import com.cooksys.SocialMedia.exceptions.BadRequestException;
import com.cooksys.SocialMedia.exceptions.NotAuthorizedException;
import com.cooksys.SocialMedia.exceptions.NotFoundException;
import com.cooksys.SocialMedia.mappers.TweetMapper;
import com.cooksys.SocialMedia.mappers.UserMapper;
import com.cooksys.SocialMedia.repositories.TweetRepository;
import com.cooksys.SocialMedia.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import com.cooksys.SocialMedia.services.UserService;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final TweetRepository tweetRepository;
    private final TweetMapper tweetMapper;

    @Override
    public List<UserResponseDto> getAllUsers() {
        return userMapper.entitiesToDtos(userRepository.findByDeletedFalse());
    }

    @Override
    public UserResponseDto getUserByUsername(String username) {
        if (!validateUserExists(username)) {
            throw new NotFoundException("User not found or is deleted.");
        }
        Optional<User> optionalUser = userRepository.findByCredentials_Username(username);
        User user = optionalUser.orElse(null);
        
        return userMapper.entityToDto(user);
    }

    @Override
    public UserResponseDto createUser(UserRequestDto userRequestDto) {
//        Validate input fields
        if (userRequestDto == null
                || userRequestDto.getCredentials() == null
                || userRequestDto.getProfile() == null
                || userRequestDto.getCredentials().getUsername() == null
                || userRequestDto.getCredentials().getPassword() == null
                || userRequestDto.getProfile().getEmail() == null) {
            throw new BadRequestException("Missing required fields");
        }
//        Check if username is available
        String username = userRequestDto.getCredentials().getUsername();
        if (!validateUsernameAvailable(username)) {
            throw new BadRequestException("Username is already taken.");
        }
//        Check whether soft deleted user exists and if deleted, reactivate them
        Optional<User> optionalUser = userRepository.findByCredentials_Username(username);
        User existingUser = optionalUser.orElse(null);
        if (existingUser != null && existingUser.isDeleted()) {
            existingUser.setDeleted(false);
            existingUser.setProfile(userMapper.dtoToEntity(userRequestDto).getProfile());
            existingUser.setCredentials(userMapper.dtoToEntity(userRequestDto).getCredentials());
            userRepository.save(existingUser);
            return userMapper.entityToDto(existingUser);
        }

//        Create new User from DTO
        User newUser = userMapper.dtoToEntity(userRequestDto);
        newUser.setJoined(new java.sql.Timestamp(System.currentTimeMillis()));
        newUser.setDeleted(false);

//        Save new user to DB
        User savedUser = userRepository.save(newUser);
        return userMapper.entityToDto(savedUser);
    }

    @Override
    public UserResponseDto updateUser(String username, UserRequestDto userRequestDto) {
        if (!validateUserExists(username)) {
            throw new NotFoundException("User not found or is deleted.");
        }

//        Validate required fields, but you only need credentials to get update
        if (userRequestDto == null
                || userRequestDto.getCredentials() == null
                || userRequestDto.getProfile() == null
                || userRequestDto.getCredentials().getUsername() == null
                || userRequestDto.getCredentials().getPassword() == null) {
            throw new BadRequestException("Missing required fields");
        }

//        Find user by username
        Optional<User> optionalUser = userRepository.findByCredentials_Username(username);
        User user = optionalUser.orElse(null);

//        Validate credentials
        String reqUsername = userRequestDto.getCredentials().getUsername();
        String reqPassword = userRequestDto.getCredentials().getPassword();
        String userUsername = user.getCredentials().getUsername();
        String userPassword = user.getCredentials().getPassword();
        if (!userUsername.equals(reqUsername) || !userPassword.equals(reqPassword)) {
            throw new NotAuthorizedException("Credentials do not match user.");
        }

//        Update profile fields - only update non-null fields
        if (userRequestDto.getProfile().getFirstName() != null) {
            user.getProfile().setFirstName(userRequestDto.getProfile().getFirstName());
        }
        if (userRequestDto.getProfile().getLastName() != null) {
            user.getProfile().setLastName(userRequestDto.getProfile().getLastName());
        }
        if (userRequestDto.getProfile().getEmail() != null) {
            user.getProfile().setEmail(userRequestDto.getProfile().getEmail());
        }
        if (userRequestDto.getProfile().getPhone() != null) {
            user.getProfile().setPhone(userRequestDto.getProfile().getPhone());
        }

        userRepository.save(user);
        return userMapper.entityToDto(user);
    }

    @Override
    public UserResponseDto deleteUser(String username, CredentialsDto credentialsDto) {
        if (!validateUserExists(username)) {
            throw new NotFoundException("User not found or already deleted.");
        }
        if (credentialsDto == null
                || credentialsDto.getUsername() == null
                || credentialsDto.getPassword() == null) {
            throw new BadRequestException("Missing credentials.");
        }

        Optional<User> optionalUser = userRepository.findByCredentials_Username(username);
        User user = optionalUser.orElse(null);

//        Validate credentials
        String reqUsername = credentialsDto.getUsername();
        String reqPassword = credentialsDto.getPassword();
        String userUsername = user.getCredentials().getUsername();
        String userPassword = user.getCredentials().getPassword();

        if (!userUsername.equals(reqUsername) || !userPassword.equals(reqPassword)) {
            throw new NotAuthorizedException("Credentials do not match user.");
        }

//        Not sure if it's necessary to map before setting delete to true but just in case
        UserResponseDto responseDto = userMapper.entityToDto(user);
        user.setDeleted(true);
        userRepository.save(user);
        return responseDto;
    }

    @Override
    public UserResponseDto followUser(String username, CredentialsDto credentialsDto) {
        if (!validateUserExists(username)) {
            throw new NotFoundException("User to follow not found or is deleted.");
        }

        if (credentialsDto == null
                || credentialsDto.getUsername() == null
                || credentialsDto.getPassword() == null) {
            throw new BadRequestException("Missing credentials.");
        }

        //        Fetch both Followed and Follower Users
        Optional<User> optionalFollowed = userRepository.findByCredentials_Username(username);
        User followedUser = optionalFollowed.orElse(null);
        Optional<User> optionalFollower = userRepository.findByCredentials_Username(credentialsDto.getUsername());
        User followerUser = optionalFollower.orElse(null);

//        Check that both users exist and are not deleted
        if (followerUser == null || followerUser.isDeleted()) {
            throw new NotFoundException("Follower not found or is deleted.");
        }
        if (followedUser == null || followedUser.isDeleted()) {
            throw new NotFoundException("User to follow not found or is deleted.");
        }

        //        Validate credentials
        String reqPassword = credentialsDto.getPassword();
        String userPassword = followerUser.getCredentials().getPassword();
        if (!userPassword.equals(reqPassword)) {
            throw new NotAuthorizedException("Credentials do not match follower.");
        }

//        Prevent a user from following themselves
        if (followerUser.equals(followedUser)) {
            throw new BadRequestException("User cannot follow themselves.");
        }

//        Check that new follow isn't already followed

        if (followerUser.getFollowedUsers().contains(followedUser)) {
            throw new BadRequestException("Already following this user.");
        }

        followerUser.getFollowedUsers().add(followedUser);
        followedUser.getFollowers().add(followerUser);

        userRepository.save(followerUser);
        userRepository.save(followedUser);

        return userMapper.entityToDto(followedUser);
    }

    @Override
    public UserResponseDto unfollowUser(String username, CredentialsDto credentialsDto) {
        if (credentialsDto == null
                || credentialsDto.getUsername() == null
                || credentialsDto.getPassword() == null) {
            throw new BadRequestException("Missing credentials.");
        }
        Optional<User> optionalFollowed = userRepository.findByCredentials_Username(username);
        User followedUser = optionalFollowed.orElse(null);

        if (followedUser == null || followedUser.isDeleted()) {
            throw new NotFoundException("User to unfollow not found or is deleted.");
        }

        Optional<User> optionalFollower = userRepository.findByCredentials_Username(credentialsDto.getUsername());
        User followerUser = optionalFollower.orElse(null);

        if (followerUser == null || followerUser.isDeleted()) {
            throw new NotFoundException("Follower not found or is deleted.");
        }

        String reqPassword = credentialsDto.getPassword();
        String userPassword = followerUser.getCredentials().getPassword();
        if (!userPassword.equals(reqPassword)) {
            throw new NotAuthorizedException("Credentials do not match follower.");
        }
        if (!followerUser.getFollowedUsers().contains(followedUser)) {
            throw new BadRequestException("Not following this user.");
        }
        followerUser.getFollowedUsers().remove(followedUser);
        followedUser.getFollowers().remove(followerUser);

        userRepository.save(followerUser);
        userRepository.save(followedUser);

        return userMapper.entityToDto(followedUser);
    }

    @Override
    public List<TweetResponseDto> getAllTweets(String username) {
        if (!validateUserExists(username)) {
            throw new NotFoundException("User not found or is deleted.");
        }
        Optional<User> optionalUser = userRepository.findByCredentials_Username(username);
        User user = optionalUser.orElse(null);

//        Get stream of User's tweets, then filter by not deleted and put in reverse chron order
        List<Tweet> tweets = user.getTweets().stream()
                .filter(tweet -> !tweet.isDeleted())
                .sorted((t1, t2) -> t2.getPosted().compareTo(t1.getPosted()))
                .collect(Collectors.toList());

        return tweetMapper.entitiesToDtos(tweets);
    }

    @Override
    public List<TweetResponseDto> getUserFeed(String username) {
        if (!validateUserExists(username)) {
            throw new NotFoundException("User not found or is deleted.");
        }

        Optional<User> optionalUser = userRepository.findByCredentials_Username(username);
        User user = optionalUser.orElse(null);

//        Get all of User's undeleted Tweets
        List<Tweet> ownTweets = user.getTweets().stream()
                .filter(tweet -> !tweet.isDeleted())
                .toList();

//        Get all undeleted Tweets of User's followedUsers
        List<Tweet> followedTweets = user.getFollowedUsers().stream()
                .filter(followedUser -> !followedUser.isDeleted())
                .flatMap(followedUser -> followedUser.getTweets().stream())
                .filter(tweet -> !tweet.isDeleted())
                .toList();

//        Add all Tweets to List
        List<Tweet> allTweets = new java.util.ArrayList<>();
        allTweets.addAll(ownTweets);
        allTweets.addAll(followedTweets);

//        Sort in reverse chron order
        allTweets.sort((t1, t2) -> t2.getPosted().compareTo(t1.getPosted()));

        return tweetMapper.entitiesToDtos(allTweets);
    }

    @Override
    public List<TweetResponseDto> getUserMentions(String username) {
        if (!validateUserExists(username)) {
            throw new NotFoundException("User not found or is deleted.");
        }
        Optional<User> optionalUser = userRepository.findByCredentials_Username(username);
        User user = optionalUser.orElse(null);

        List<Tweet> allTweets = tweetRepository.findAll();

//        Filter for non-deleted tweets mentioning User
        List<Tweet> mentionedTweets = allTweets.stream()
                .filter(tweet -> !tweet.isDeleted())
                .filter(tweet -> tweet.getContent() != null && tweet.getContent().contains("@" + username))
                .sorted((t1, t2) -> t2.getPosted().compareTo(t1.getPosted()))
                .collect(Collectors.toList());

        return tweetMapper.entitiesToDtos(mentionedTweets);
    }

    @Override
    public List<UserResponseDto> getUserFollowers(String username) {
        if (!validateUserExists(username)) {
            throw new NotFoundException("User not found or is deleted.");
        }
        Optional<User> optionalUser = userRepository.findByCredentials_Username(username);
        User user = optionalUser.orElse(null);

//        Get non-deleted followers
        List<User> activeFollowers = user.getFollowers().stream()
                .filter(follower -> !follower.isDeleted())
                .collect(Collectors.toList());

        return userMapper.entitiesToDtos(activeFollowers);
    }

    @Override
    public List<UserResponseDto> getUserFollowedUsers(String username) {
        if (!validateUserExists(username)) {
            throw new NotFoundException("User not found or is deleted.");
        }
        Optional<User> optionalUser = userRepository.findByCredentials_Username(username);
        User user = optionalUser.orElse(null);

        List<User> activeFollowedUsers = user.getFollowedUsers().stream()
                .filter(followedUser -> !followedUser.isDeleted())
                .collect(Collectors.toList());

        return userMapper.entitiesToDtos(activeFollowedUsers);
    }

    @Override
    public boolean validateUserExists(String username) {
        Optional<User> optionalUser = userRepository.findByCredentials_Username(username);
        return optionalUser.isPresent() && !optionalUser.get().isDeleted();
    }

    @Override
    public boolean validateUsernameAvailable(String username) {
        Optional<User> optionalUser = userRepository.findByCredentials_Username(username);
        return !optionalUser.isPresent() || optionalUser.get().isDeleted();
    }
}