package com.cooksys.SocialMedia.controllers.advice;


import com.cooksys.SocialMedia.dtos.ErrorDto;
import com.cooksys.SocialMedia.exceptions.BadRequestException;
import com.cooksys.SocialMedia.exceptions.NotAuthorizedException;
import com.cooksys.SocialMedia.exceptions.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

/*
* Still todo:
* - Implement these in Validation Services Implementation (need to ask in office hours if that's right though).
* - At the end of validation methods, simply throw a BadRequestException, NotFoundException etc. as defined in this package and then pass
* in a message.
* - Add @ResponseStatus(HttpStatus.STATUS) (CREATED, NOT_FOUND, etc.) annotation to Controller methods once
* this is all set up and hooked up with Validation Services.
* */

@ControllerAdvice(basePackages = { "com.cooksys.SocialMedia.controllers" })
@ResponseBody
public class SocialMediaControllerAdvice {

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(BadRequestException.class)
    public ErrorDto handleBadRequestException(HttpServletRequest request, BadRequestException badRequestException) {
        return new ErrorDto(badRequestException.getMessage());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NotFoundException.class)
    public ErrorDto handleNotFoundException(HttpServletRequest request, NotFoundException notFoundException) {
        return new ErrorDto(notFoundException.getMessage());
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(NotAuthorizedException.class)
    public ErrorDto handleNotAuthorizedException(HttpServletRequest request, NotAuthorizedException notAuthorizedException) {
        return new ErrorDto(notAuthorizedException.getMessage());
    }

}
