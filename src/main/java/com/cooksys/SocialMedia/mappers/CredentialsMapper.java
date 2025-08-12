// Mapper (DONE)
package com.cooksys.SocialMedia.mappers;

import org.springframework.stereotype.Component;

import com.cooksys.SocialMedia.dtos.CredentialsDto;
import com.cooksys.SocialMedia.Credentials;

@Component
public class CredentialsMapper {

    public CredentialsDto entityToDto(Credentials credentials) {
        if (credentials == null) {
            return null;
        }
        
        CredentialsDto dto = new CredentialsDto();
        dto.setUsername(credentials.getUsername());
        dto.setPassword(credentials.getPassword());
        
        return dto;
    }

    public Credentials dtoToEntity(CredentialsDto credentialsDto) {
        if (credentialsDto == null) {
            return null;
        }
        
        Credentials credentials = new Credentials();
        credentials.setUsername(credentialsDto.getUsername());
        credentials.setPassword(credentialsDto.getPassword());
        
        return credentials;
    }
}
