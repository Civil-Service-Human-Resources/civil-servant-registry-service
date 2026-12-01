package uk.gov.cshr.civilservant.client.identity.oauth;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.DefaultUriBuilderFactory;
import uk.gov.cshr.civilservant.client.HttpClient;
import uk.gov.cshr.civilservant.client.IHttpClient;

@Service
@RequiredArgsConstructor
public class OauthClientFactory {
    private final RestTemplateOAuthInterceptor restTemplateOAuthInterceptor;

    public IHttpClient build(String baseUrl){
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setUriTemplateHandler(
                new DefaultUriBuilderFactory(baseUrl)
        );
        restTemplate.getInterceptors().add(restTemplateOAuthInterceptor);
        return new HttpClient(restTemplate);
    }
}
