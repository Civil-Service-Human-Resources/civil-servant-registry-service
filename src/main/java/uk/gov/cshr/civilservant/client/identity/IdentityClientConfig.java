package uk.gov.cshr.civilservant.client.identity;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import uk.gov.cshr.civilservant.client.IHttpClient;
import uk.gov.cshr.civilservant.client.identity.oauth.OauthClientFactory;

@Configuration
@RequiredArgsConstructor
public class IdentityClientConfig {
    @Value("${oauth.serviceUrl}")
    private String identityServiceBaseUrl;

    private final OauthClientFactory oauthClientFactory;

    @Bean(name = "identityHttpClient")
    IHttpClient identityHttpClient(){
        return oauthClientFactory.build(identityServiceBaseUrl);
    }
}
