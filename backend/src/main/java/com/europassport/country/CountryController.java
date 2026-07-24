package com.europassport.country;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.europassport.auth.AuthUtils;
import com.europassport.auth.JwtAuthFilter;
import com.europassport.post.PostRepository;
import com.europassport.post.TransportMode;

@RestController
@RequestMapping("/api/countries")
public class CountryController {

    private final CountryRepository countryRepository;
    private final PostRepository postRepository;

    public CountryController(CountryRepository countryRepository,
                             PostRepository postRepository) {
        this.countryRepository = countryRepository;
        this.postRepository = postRepository;
    }

    @GetMapping
    public List<CountryView> getAllCountries(
            @RequestAttribute(name = JwtAuthFilter.CURRENT_USER_ID, required = false) Long userId) {
        Long uid = AuthUtils.requireUserId(userId);
        Map<String, Long> counts = postCountsByUser(uid);
        return countryRepository.findAll()
                .stream()
                .map(c -> CountryView.from(c, counts.getOrDefault(c.getCode(), 0L), 0L))
                .toList();
    }

    @GetMapping("/{code}")
    public ResponseEntity<CountryView> getCountry(
            @PathVariable String code,
            @RequestAttribute(name = JwtAuthFilter.CURRENT_USER_ID, required = false) Long userId) {
        Long uid = AuthUtils.requireUserId(userId);
        String cc = code.toUpperCase();
        long total = postRepository.countByCountryCodeAndUserId(cc, uid);
        long green = postRepository.countByCountryCodeAndUserIdAndTransportModeIn(
                cc, uid, TransportMode.greenModes());
        return countryRepository.findById(cc)
                .map(c -> CountryView.from(c, total, green))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private Map<String, Long> postCountsByUser(Long userId) {
        Map<String, Long> counts = new HashMap<>();
        for (PostRepository.CountryPostCount row : postRepository.countGroupedByCountryForUser(userId)) {
            counts.put(row.getCountryCode(), row.getCount());
        }
        return counts;
    }

    public record CountryView(String code, String name, String flag,
                              long postCount, boolean unlocked, long greenCount) {
        static CountryView from(Country c, long postCount, long greenCount) {
            return new CountryView(
                    c.getCode(), c.getName(), c.getFlag(),
                    postCount, postCount > 0, greenCount);
        }
    }
}
