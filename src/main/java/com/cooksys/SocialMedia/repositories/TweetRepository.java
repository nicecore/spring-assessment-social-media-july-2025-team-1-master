package com.cooksys.SocialMedia.repositories;

import com.cooksys.SocialMedia.entities.Tweet;
import com.cooksys.SocialMedia.entities.User; // Assuming you have a User entity
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TweetRepository extends JpaRepository<Tweet, Long> {

    // For /tweets/{id}/likes - get users who liked a tweet
    // This is handled by the Tweet entity's 'likes' collection, so you'd fetch the tweet and then its likes.
    // No direct repository method needed here for 'List<Tweet> findByLikes_UserId(Long userId);'
    // The service method `getTweetsByLikes(Long id)` implies getting tweets liked by a specific user.
    // So, it should be:
    List<Tweet> findByLikesContainingAndDeletedFalseOrderByPostedDesc(User user); // For /users/@{username}/likes (if you had one)
    // For /tweets/{id}/likes, you'd get the tweet by ID and then access its 'likes' collection.

    // For /tweets/{id}/reposts - get reposts of a specific tweet
    List<Tweet> findByRepostOfAndDeletedFalseOrderByPostedDesc(Tweet originalTweet);

    // For /tweets/{id}/replies - get replies to a specific tweet
    List<Tweet> findByInReplyToAndDeletedFalseOrderByPostedDesc(Tweet originalTweet);

    // New methods based on service interface and Postman collection:

    // For getAllTweets() and user feeds/tweets:
    List<Tweet> findAllByDeletedFalseOrderByPostedDesc(); // Get all non-deleted tweets, ordered by most recent

    // For getTweetById(Long id):
    // JpaRepository's findById(Long id) is sufficient, but you might want to ensure it's not deleted.
    Optional<Tweet> findByIdAndDeletedFalse(Long id);

}
