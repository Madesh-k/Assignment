package com.example.Assignment.Service;

import com.example.Assignment.Model.Account;
import com.example.Assignment.Model.Post;
import com.example.Assignment.Repository.AccountRepository;
import com.example.Assignment.Repository.PostRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService {

    @Autowired
    private ViralityService viralityService;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private AccountRepository accountRepository;

    public ResponseEntity<String> createPost(Long authorId, String content) {
         Account author = accountRepository.findById(authorId)
                .orElseThrow(() -> new RuntimeException("Author not found"));

        Post post = new Post();
        post.setContent(content);
        post.setAuthor(author);
        post.setViralityScore(0); // Starts at 0
        postRepository.save(post);
        return new ResponseEntity<>("Successfully posted", HttpStatus.OK);
    }

    public ResponseEntity<String> deletePost(Long authorId,Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        // 2. Security Check: Does this post actually belong to the author?
        if (!post.getAuthor().getId().equals(authorId)) {
            return new ResponseEntity<>("Unauthorized: Post does not belong to this author", HttpStatus.FORBIDDEN);
        }

        // 3. Delete from the DATABASE using the Repository
        postRepository.delete(post);

        return new ResponseEntity<>("Successfully deleted", HttpStatus.ACCEPTED);
    }


    @Transactional
    public void likePost(Long authorId, Long postId) {
        // ✅ Call the corrected method name: findByAuthorIdAndId
        Post post = postRepository.findByAuthorIdAndId(authorId, postId)
                .orElseThrow(() -> new RuntimeException("Post not found for this author"));

        // Update Virality Score (+10 for a like)
        post.setViralityScore(post.getViralityScore() + 10);

        viralityService.updateScore(postId, "LIKE", false);

        postRepository.save(post);
    }

    public ResponseEntity<List<Post>> getAllPostsByUserId(Long authorId) {
        // 1. Verify if the account (User or Bot) exists
        if (!accountRepository.existsById(authorId)) {
            throw new RuntimeException("Account with ID " + authorId + " not found");
        }

        // 2. Fetch all posts for this author
        List<Post> posts = postRepository.findByAuthorId(authorId);

        // 3. Return the list with a 200 OK status
        return ResponseEntity.ok(posts);
    }
}
