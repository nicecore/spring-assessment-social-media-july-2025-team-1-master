package com.cooksys.SocialMedia.controllers;


import com.cooksys.SocialMedia.dtos.CredentialsDto;
import com.cooksys.SocialMedia.services.ValidationService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/validate")
public class ValidationController {

    private final ValidationService validationService;

    @GetMapping("/tag/exists/{label}")
    public boolean validateHashtag(@PathVariable String label){
        return validationService.validateHashtag(label);
    }

    @GetMapping("/username/exists/@{username}")
    public boolean validateUsernameExists(@PathVariable String username){
        return validationService.validateUsernameExists(username);
    }

    @GetMapping("/username/available/@{username}")
    public boolean validateAvailableUsername(@PathVariable String username){
        return validationService.validateAvailableUsername(username);
    }
}