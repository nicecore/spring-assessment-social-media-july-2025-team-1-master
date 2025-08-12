/**
 * Embeddable Credentials Entity
 * 
 * Purpose: Stores user authentication credentials (username and password)
 * 
 * Implementation Notes:
 * - Annotate with @Embeddable to be embedded in User entity
 * - Add fields: username (String) and password (String)
 * - Add appropriate getters and setters
 * - No @Id needed as this is embedded
 * - Used for user authentication and validation across endpoints
 */
package com.cooksys.SocialMedia;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Credentials {
    
    private String username;
    private String password;
}
