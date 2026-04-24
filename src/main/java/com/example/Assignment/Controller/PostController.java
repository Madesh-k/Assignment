package com.example.Assignment.Controller;

import com.example.Assignment.Model.Comment;
import com.example.Assignment.Model.Post;
import com.example.Assignment.Service.CommentService;
import com.example.Assignment.Service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private CommentService commentService;

    @PostMapping
    public ResponseEntity<String> createPost(@RequestParam Long authorId, @RequestBody String content) {
        return postService.createPost(authorId, content);
    }
    
    @GetMapping("/{authorId}")
    public ResponseEntity<List<Post>> getAllPosts(@PathVariable Long authorId) {
        return postService.getAllPostsByUserId(authorId);
    }
    
    @DeleteMapping("/{authorId}/delete/{postId}")
    public ResponseEntity<String> deletePost(@PathVariable Long authorId,@PathVariable Long postId) {
        return postService.deletePost(authorId,postId);
    }

    // 2. Add a comment (with depth and bot checks)
    @PostMapping("/{authorId}/{postId}/addcomments")
    public ResponseEntity<Comment> addComment(
            @PathVariable Long postId,
            @PathVariable Long authorId,
            @RequestParam(required = false) Long parentId,
            @RequestBody String content) {
        return ResponseEntity.ok(commentService.addComment(authorId, postId, parentId, content));
    }

    // 3. Like a post (Phase 2 Virality)
    @PostMapping("/{authorId}/{postId}/like")
    public ResponseEntity<String> likePost(@PathVariable Long authorId,@PathVariable Long postId) {
        postService.likePost(authorId, postId);
        return ResponseEntity.ok("Post liked successfully!");
    }

    //4. All Comments of a post
    @GetMapping("/{authorId}/{postId}/comments")
    public ResponseEntity<List<Comment>> getAllComments(@PathVariable Long authorId, @PathVariable Long postId) {
        return commentService.getAllCommentsOfThePost(authorId,postId);
    }
}
