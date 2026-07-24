package com.europassport.post;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
import com.europassport.country.CountryRepository;
import com.europassport.user.User;
import com.europassport.user.UserRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/countries/{code}/posts")
public class PostController {

    private final PostRepository postRepository;
    private final CountryRepository countryRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public PostController(PostRepository postRepository,
                          CountryRepository countryRepository,
                          CommentRepository commentRepository,
                          UserRepository userRepository) {
        this.postRepository = postRepository;
        this.countryRepository = countryRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<PostView> getPosts(@PathVariable String code) {
        String cc = code.toUpperCase();
        requireCountry(cc);

        List<Post> posts = postRepository.findByCountryCodeOrderByCreatedAtDesc(cc);

        List<Long> ids = posts.stream().map(Post::getId).toList();

        Map<Long, List<CommentView>> commentsByPost = commentRepository
                .findByPostIdInOrderByCreatedAtAsc(ids)
                .stream()
                .map(CommentView::from)
                .collect(Collectors.groupingBy(CommentView::postId));

        return posts.stream()
                .map(p -> PostView.from(p, commentsByPost.getOrDefault(p.getId(), List.of())))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostView createPost(@PathVariable String code,
                               @RequestAttribute(name = JwtAuthFilter.CURRENT_USER_ID, required = false) Long userId,
                               @Valid @RequestBody CreatePostRequest request) {
        Long uid = AuthUtils.requireUserId(userId);
        String cc = code.toUpperCase();
        requireCountry(cc);

        User user = userRepository.findById(uid)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Compte introuvable."));

        Post post = new Post(
                cc,
                uid,
                user.getUsername(),
                request.title(),
                request.content(),
                request.transportMode()
        );
        Post saved = postRepository.save(post);
        return PostView.from(saved, List.of());
    }

    private void requireCountry(String code) {
        if (!countryRepository.existsById(code)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Pays inconnu : " + code);
        }
    }

    public record CreatePostRequest(
            @NotBlank String title,
            @NotBlank String content,
            @NotNull TransportMode transportMode
    ) {
    }

    public record PostView(
            Long id,
            String author,
            String title,
            String content,
            TransportView transport,
            Instant createdAt,
            int likeCount,
            List<CommentView> comments
    ) {
        static PostView from(Post p, List<CommentView> comments) {
            TransportMode m = p.getTransportMode();
            return new PostView(
                    p.getId(),
                    p.getAuthor(),
                    p.getTitle(),
                    p.getContent(),
                    new TransportView(m.name(), m.getLabel(), m.getEmoji(), m.isGreen()),
                    p.getCreatedAt(),
                    p.getLikeCount(),
                    comments
            );
        }
    }

    public record TransportView(String mode, String label, String emoji, boolean green) {
    }

    public record CommentView(Long id, Long postId, String author, String text, Instant createdAt) {
        static CommentView from(Comment c) {
            return new CommentView(c.getId(), c.getPostId(), c.getAuthor(),
                    c.getText(), c.getCreatedAt());
        }
    }
}
