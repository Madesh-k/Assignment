package com.example.Assignment.Service;

import com.example.Assignment.Model.*;
import com.example.Assignment.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    @Autowired
    NotificationService notificationService;
    @Autowired
    private ViralityService viralityService;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private AccountRepository accountRepository;

    @Transactional
    public Comment addComment(Long authorId, Long postId, Long parentId, String content) {

        Account author = accountRepository.findById(authorId).orElseThrow();

        if (author instanceof Bot && !viralityService.isBotAllowedToReply(postId, authorId)) {
            throw new RuntimeException("Blocked"); // 🛑 Transaction never starts
        }

        // 🛡️ 1. Horizontal Cap (100-reply limit)
        if (author instanceof Bot) {
            if (!viralityService.isBotAllowedToReply(postId, authorId)) {
                throw new RuntimeException("Spam Blocked: Bot reply limit reached.");
            }
        }

        Post post = postRepository.findById(postId).orElseThrow();
        Comment comment = new Comment();
        comment.setAuthor(author);
        comment.setPost(post);
        comment.setContent(content);

        if (parentId != null) {
            Comment parent = commentRepository.findById(parentId).orElseThrow();

            // ⏳ 2. PHASE 2: COOLDOWN LOCK
            // If a BOT is replying to a HUMAN, check the 10-minute lock
            if (author instanceof Bot && parent.getAuthor() instanceof User) {
                boolean inCooldown = viralityService.isBotInCooldown(authorId, parent.getAuthor().getId());
                if (inCooldown) {
                    throw new RuntimeException("Cooldown: Bot must wait 10 minutes to reply to this user again.");
                }
            }

            if (parent.getDepthLevel() >= 20) throw new RuntimeException("Depth limit reached.");

            comment.setParentComment(parent);
            comment.setDepthLevel(parent.getDepthLevel() + 1);
        } else {
            comment.setDepthLevel(0);
        }

        // Trigger Phase 3 Notifications after the comment is prepared
        if (author instanceof Bot) {
            // We notify the owner of the POST about the Bot's reply
            notificationService.handleBotNotification(post.getAuthor().getId(), ((Bot) author).getUsername());
        }


        viralityService.updateScore(postId, "COMMENT", author instanceof Bot);
        return commentRepository.save(comment);
    }

    public ResponseEntity<List<Comment>> getAllCommentsOfThePost(Long authorId, Long postId) {

        // Match the new repository method name
        List<Comment> comments = commentRepository.findByAuthorIdAndPostId(authorId, postId);

        if (comments.isEmpty()) {
            // Returns 204 No Content if the list is empty
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(comments);
    }
}