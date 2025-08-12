package com.cooksys.SocialMedia.entities;

import com.cooksys.SocialMedia.Credentials;
import com.cooksys.SocialMedia.Profile;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "user_table")
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    private Credentials credentials;

    @Embedded
    private Profile profile;
    
    @Column(nullable = false)
    private Timestamp joined;
    
    @Column(nullable = false)
    private boolean deleted = false;

//    Relationships

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL)
    private List<Tweet> tweets = new ArrayList<>();

    @ManyToMany
    private List<User> followedUsers = new ArrayList<>();

    @ManyToMany(mappedBy = "followedUsers")
    private List<User> followers = new ArrayList<>();

    @ManyToMany
    private List<Tweet> likedTweets = new ArrayList<>();

    @ManyToMany(mappedBy = "mentionedUsers")
    private List<Tweet> mentioningTweets = new ArrayList<>();
}























