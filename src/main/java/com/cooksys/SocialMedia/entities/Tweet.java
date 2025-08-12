package com.cooksys.SocialMedia.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity
public class Tweet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String content;
    
    @Column(nullable = false)
    private LocalDateTime posted;
    
    @Column(nullable = false) // This cannot be a null
    private boolean deleted = false;

    @ManyToOne
    private Tweet inReplyTo;

    @ManyToOne
    private Tweet repostOf;


    @ManyToOne
    @JoinColumn(name = "author_id") // Specifies the foreign key column in the tweet table
    private User author; // User entity SHOULD exist now.

    @ManyToMany
    private List<User> mentionedUsers = new ArrayList<>();


    @ManyToMany
    @JoinTable(
            name = "tweet_hashtags", // Name of the join table
            joinColumns = @JoinColumn(name = "tweet_id"), // Column in join table referring to Tweet
            inverseJoinColumns = @JoinColumn(name = "hashtag_id") // Column in join table referring to Hashtag
    )
    private List<Hashtag> hashtags = new ArrayList<>(); // Initialize to prevent NullPointerException

    @ManyToMany
    @JoinTable(
            name = "tweet_likes", // Name of the join table for likes
            joinColumns = @JoinColumn(name = "tweet_id"), // Column in join table referring to Tweet
            inverseJoinColumns = @JoinColumn(name = "user_id") // Column in join table referring to User (who liked)
    )
    private List<User> likes = new ArrayList<>();

    public Tweet() {}

    public Tweet(String content) {
        this.content = content;
    }

}
