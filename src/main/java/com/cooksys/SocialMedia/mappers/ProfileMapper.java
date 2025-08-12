// Mapper (DONE)
package com.cooksys.SocialMedia.mappers;

import org.springframework.stereotype.Component;

import com.cooksys.SocialMedia.dtos.ProfileDto;
import com.cooksys.SocialMedia.Profile;

@Component
public class ProfileMapper {

    public ProfileDto entityToDto(Profile profile) {
        if (profile == null) {
            return null;
        }
        
        ProfileDto dto = new ProfileDto();
        dto.setFirstName(profile.getFirstName());
        dto.setLastName(profile.getLastName());
        dto.setEmail(profile.getEmail());
        dto.setPhone(profile.getPhone());
        
        return dto;
    }

    public Profile dtoToEntity(ProfileDto profileDto) {
        if (profileDto == null) {
            return null;
        }
        
        Profile profile = new Profile();
        profile.setFirstName(profileDto.getFirstName());
        profile.setLastName(profileDto.getLastName());
        profile.setEmail(profileDto.getEmail());
        profile.setPhone(profileDto.getPhone());
        
        return profile;
    }
}
