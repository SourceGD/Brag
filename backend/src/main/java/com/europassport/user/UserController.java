package com.europassport.user;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.europassport.auth.AuthUtils;
import com.europassport.auth.JwtAuthFilter;
import com.europassport.country.CountryRepository;
import com.europassport.post.PostRepository;
import com.europassport.post.TransportMode;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final CountryRepository countryRepository;
    private final PostRepository postRepository;

    public UserController(UserRepository userRepository,
                          CountryRepository countryRepository,
                          PostRepository postRepository) {
        this.userRepository = userRepository;
        this.countryRepository = countryRepository;
        this.postRepository = postRepository;
    }

    @GetMapping("/{username}")
    public UserProfileView getProfile(
            @PathVariable String username,
            @RequestAttribute(name = JwtAuthFilter.CURRENT_USER_ID, required = false) Long viewerId) {
        AuthUtils.requireUserId(viewerId);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Utilisateur introuvable : " + username));

        Map<String, Long> counts = new HashMap<>();
        for (PostRepository.CountryPostCount row : postRepository.countGroupedByCountryForUser(user.getId())) {
            counts.put(row.getCountryCode(), row.getCount());
        }

        List<CountryStamp> countries = countryRepository.findAll().stream()
                .map(c -> {
                    long pc = counts.getOrDefault(c.getCode(), 0L);
                    return new CountryStamp(c.getCode(), c.getName(), c.getFlag(), pc, pc > 0);
                })
                .toList();

        long unlockedCount = countries.stream().filter(CountryStamp::unlocked).count();
        long postCount = counts.values().stream().mapToLong(Long::longValue).sum();
        long greenCount = postRepository.countByUserIdAndTransportModeIn(
                user.getId(), TransportMode.greenModes());

        return new UserProfileView(user.getUsername(), unlockedCount, countries.size(),
                postCount, greenCount, countries);
    }

    public record UserProfileView(String username, long unlockedCount, long totalCountries,
                                  long postCount, long greenCount, List<CountryStamp> countries) {
    }

    public record CountryStamp(String code, String name, String flag, long postCount, boolean unlocked) {
    }
}
