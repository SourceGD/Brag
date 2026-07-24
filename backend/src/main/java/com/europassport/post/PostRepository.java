package com.europassport.post;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long> {

    List<Post> findByCountryCodeOrderByCreatedAtDesc(String countryCode);

    long countByCountryCode(String countryCode);

    long countByCountryCodeAndTransportModeIn(String countryCode, Collection<TransportMode> modes);

    long countByCountryCodeAndUserId(String countryCode, Long userId);

    long countByCountryCodeAndUserIdAndTransportModeIn(
            String countryCode, Long userId, Collection<TransportMode> modes);

    long countByUserIdAndTransportModeIn(Long userId, Collection<TransportMode> modes);

    @Query("select p.countryCode as countryCode, count(p) as count "
            + "from Post p where p.userId = :userId group by p.countryCode")
    List<CountryPostCount> countGroupedByCountryForUser(@Param("userId") Long userId);

    @Query("select p.countryCode as countryCode, count(p) as count "
            + "from Post p group by p.countryCode")
    List<CountryPostCount> countGroupedByCountry();

    interface CountryPostCount {
        String getCountryCode();
        long getCount();
    }
}
