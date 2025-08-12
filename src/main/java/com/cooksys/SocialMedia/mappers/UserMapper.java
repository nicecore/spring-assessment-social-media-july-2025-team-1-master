// Mapper (DONE)
package com.cooksys.SocialMedia.mappers;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import com.cooksys.SocialMedia.dtos.UserRequestDto;
import com.cooksys.SocialMedia.dtos.UserResponseDto;
import com.cooksys.SocialMedia.entities.User;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class UserMapper {
    
    private final ProfileMapper profileMapper;
    private final CredentialsMapper credentialsMapper;
    
    public UserMapper(@Lazy ProfileMapper profileMapper, @Lazy CredentialsMapper credentialsMapper) {
        this.profileMapper = profileMapper;
        this.credentialsMapper = credentialsMapper;
    }
    
    public UserResponseDto entityToDto(User user) {
        if (user == null) {
            return null;
        }
        
        UserResponseDto dto = new UserResponseDto();
        
        // Map username from credentials
        if (user.getCredentials() != null) {
            dto.setUsername(user.getCredentials().getUsername());
        }
        
        // Map profile
        if (user.getProfile() != null) {
            dto.setProfile(profileMapper.entityToDto(user.getProfile()));
        }
        
        // Map joined timestamp
        dto.setJoined(user.getJoined());
        
        // tweets field is left null as per requirement
        
        return dto;
    }
    
    public User dtoToEntity(UserRequestDto userRequestDto) {
        if (userRequestDto == null) {
            return null;
        }
        
        User user = new User();
        
        // Map credentials using CredentialsMapper
        if (userRequestDto.getCredentials() != null) {
            user.setCredentials(credentialsMapper.dtoToEntity(userRequestDto.getCredentials()));
        }
        
        // Map profile using ProfileMapper
        if (userRequestDto.getProfile() != null) {
            user.setProfile(profileMapper.dtoToEntity(userRequestDto.getProfile()));
        }
        
        return user;
    }
    
    public List<UserResponseDto> entitiesToDtos(List<User> users) {
        if (users == null) {
            return null;
        }
        
        return users.stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }
    
    public List<User> dtosToEntities(List<UserRequestDto> userRequestDtos) {
        if (userRequestDtos == null) {
            return null;
        }
        
        return userRequestDtos.stream()
                .map(this::dtoToEntity)
                .collect(Collectors.toList());
    }
}
