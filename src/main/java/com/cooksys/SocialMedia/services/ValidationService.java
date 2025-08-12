package com.cooksys.SocialMedia.services;

import com.cooksys.SocialMedia.dtos.CredentialsDto;
import com.cooksys.SocialMedia.entities.User;
import java.util.Optional;

public interface ValidationService {

    boolean validateCredentials(CredentialsDto credentialsDto);

    boolean validateUsernameExists(String username);

    boolean validateAvailableUsername(String username);
    
    boolean validateHashtag(String label);
    
    Optional<User> getUserFromCredentials(CredentialsDto credentialsDto);
}
