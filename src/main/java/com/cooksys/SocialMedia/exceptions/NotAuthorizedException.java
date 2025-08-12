package com.cooksys.SocialMedia.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class NotAuthorizedException extends RuntimeException {
    /*
     * Default serial version UID is added in video, but I think modern Spring/IDE takes care of that.
     * */
    private String message;

}
