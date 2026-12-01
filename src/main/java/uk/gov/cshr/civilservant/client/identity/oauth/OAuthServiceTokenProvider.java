package uk.gov.cshr.civilservant.client.identity.oauth;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OAuthServiceTokenProvider {
    private final OAuthClient oAuthClient;

    @Cacheable("service-token")
    public OAuthToken getCachedToken() {
        OAuthToken token = oAuthClient.getAccessToken();
        token.setExpiryDateTime(
                LocalDateTime.now().plusSeconds(token.getExpiresIn())
        );
        return token;
    }

    @CacheEvict(value = "service-token", allEntries = true)
    public void evictToken() {
    }
}
