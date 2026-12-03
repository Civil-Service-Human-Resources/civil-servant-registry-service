package uk.gov.cshr.civilservant.client;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

@Slf4j
@AllArgsConstructor
public class HttpClient implements IHttpClient {
    private final RestTemplate restTemplate;

    @Override
    public <T, R> T executeRequest(RequestEntity<R> request, Class<T> responseClass) {
        ResponseEntity<T> response = restTemplate.exchange(request, responseClass);
        return response.getBody();
    }


}
