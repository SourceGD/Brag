package com.europassport.post;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.europassport.auth.AuthUtils;
import com.europassport.auth.JwtAuthFilter;
import com.europassport.post.PostController.CommentView;
import com.europassport.user.User;
import com.europassport.user.UserRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/posts/{postId}")
public class PostSocialController {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public PostSocialController(PostRepository postRepository,
                                CommentRepository commentRepository,
                                UserRepository userRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/like")
    public LikeResponse like(
            @PathVariable Long postId,
            @RequestAttribute(name = JwtAuthFilter.CURRENT_USER_ID, required = false) Long userId) {
        AuthUtils.requireUserId(userId);
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Souvenir introuvable : " + postId));
        post.like();
        postRepository.save(post);
        return new LikeResponse(post.getId(), post.getLikeCount());
    }

    @GetMapping("/comments")
    public List<CommentView> getComments(@PathVariable Long postId) {
        requirePost(postId);
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId)
                .stream()
                .map(CommentView::from)
                .toList();
    }

    @PostMapping("/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentView addComment(
            @PathVariable Long postId,
            @RequestAttribute(name = JwtAuthFilter.CURRENT_USER_ID, required = false) Long userId,
            @Valid @RequestBody CreateCommentRequest request) {
        Long uid = AuthUtils.requireUserId(userId);
        requirePost(postId);
        User user = userRepository.findById(uid)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Compte introuvable."));
        Comment saved = commentRepository.save(
                new Comment(postId, user.getUsername(), request.text()));
        return CommentView.from(saved);
    }

    private void requirePost(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Souvenir introuvable : " + postId);
        }
    }

    public record LikeResponse(Long id, int likeCount) {
    }

    public record CreateCommentRequest(
            @NotBlank String text
    ) {
    }
}
