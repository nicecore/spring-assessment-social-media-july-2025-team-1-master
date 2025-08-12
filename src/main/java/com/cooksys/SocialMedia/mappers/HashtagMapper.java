package com.cooksys.SocialMedia.mappers;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.cooksys.SocialMedia.dtos.HashtagDto;
import com.cooksys.SocialMedia.entities.Hashtag;

@Component
public class HashtagMapper {

    public HashtagDto entityToDto(Hashtag hashtag) {
        if (hashtag == null) {
            return null;
        }
        
        HashtagDto dto = new HashtagDto();
        dto.setLabel(hashtag.getLabel());
        dto.setFirstUsed(hashtag.getFirstUsed());
        dto.setLastUsed(hashtag.getLastUsed());
        
        return dto;
    }

    public Hashtag dtoToEntity(HashtagDto hashtagDto) {
        if (hashtagDto == null) {
            return null;
        }
        
        Hashtag hashtag = new Hashtag();
        hashtag.setLabel(hashtagDto.getLabel());
        hashtag.setFirstUsed(hashtagDto.getFirstUsed());
        hashtag.setLastUsed(hashtagDto.getLastUsed());
        
        return hashtag;
    }

    public List<HashtagDto> entitiesToDtos(List<Hashtag> hashtags) {
        if (hashtags == null) {
            return null;
        }
        
        return hashtags.stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }

    public List<Hashtag> dtosToEntities(List<HashtagDto> hashtagDtos) {
        if (hashtagDtos == null) {
            return null;
        }
        
        return hashtagDtos.stream()
                .map(this::dtoToEntity)
                .collect(Collectors.toList());
    }
}
