package uk.gov.cshr.civilservant.client.identity.oauth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.DefaultUriBuilderFactory;
import uk.gov.cshr.civilservant.client.HttpClient;
import uk.gov.cshr.civilservant.client.IHttpClient;

@Configuration
public class OAuthClientConfig {
    @Value("${oauth.serviceUrl}")
    private String oAuthServiceUrl;

    @Value("${oauth.clientId}")
    private String identityClientId;

    @Value("${oauth.clientSecret}")
    private String identityClientSecret;

    @Bean(name = "oAuthClient")
    public IHttpClient oauthClient() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setUriTemplateHandler(new DefaultUriBuilderFactory(oAuthServiceUrl));
        restTemplate.getInterceptors().add(new BasicAuthenticationInterceptor(identityClientId, identityClientSecret));

        return new HttpClient(restTemplate);
    }


}
