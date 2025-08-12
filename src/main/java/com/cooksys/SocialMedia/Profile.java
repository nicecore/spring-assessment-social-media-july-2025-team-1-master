package com.cooksys.SocialMedia;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Profile {

private String firstName;

private String lastName;

@Column(nullable = false)
private String email;

private String phone;
}
