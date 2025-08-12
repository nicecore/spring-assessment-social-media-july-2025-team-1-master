package com.cooksys.SocialMedia.services.impl;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.cooksys.SocialMedia.dtos.CredentialsDto;
import com.cooksys.SocialMedia.entities.Hashtag;
import com.cooksys.SocialMedia.entities.User;
import com.cooksys.SocialMedia.repositories.HashtagRepository;
import com.cooksys.SocialMedia.repositories.UserRepository;
import com.cooksys.SocialMedia.services.ValidationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ValidationServiceImpl implements ValidationService {
    
    private final UserRepository userRepository;
    private final HashtagRepository hashtagRepository;
    
    
    @Override
    public boolean validateCredentials(CredentialsDto credentialsDto) {
        if (credentialsDto == null || credentialsDto.getUsername() == null || credentialsDto.getPassword() == null) {
            return false;
        }
        
        Optional<User> user = userRepository.findByCredentials_Username(credentialsDto.getUsername());
        
        if (user.isPresent() && !user.get().isDeleted()) {
            // Check if password matches
            return user.get().getCredentials().getPassword().equals(credentialsDto.getPassword());
        }
        
        return false;
    }

    @Override
    public boolean validateUsernameExists(String username) {
        Optional<User> user = userRepository.findByCredentials_Username(username);
        return user.isPresent() && !user.get().isDeleted();
    }

    @Override
    public boolean validateAvailableUsername(String username) {
        Optional<User> user = userRepository.findByCredentials_Username(username);
        return user.isEmpty() || user.get().isDeleted();
    }

    @Override
    public boolean validateHashtag(String label) {
        Optional<Hashtag> hashtag = hashtagRepository.findByLabel(label);
        return hashtag.isPresent();
    }
    
    @Override
    public Optional<User> getUserFromCredentials(CredentialsDto credentialsDto) {
        if (!validateCredentials(credentialsDto)) {
            return Optional.empty();
        }
        
        return userRepository.findByCredentials_Username(credentialsDto.getUsername())
                .filter(user -> !user.isDeleted());
    }
}
