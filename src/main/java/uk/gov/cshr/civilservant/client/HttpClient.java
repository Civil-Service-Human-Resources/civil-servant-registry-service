package uk.gov.cshr.civilservant.client;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Slf4j
@AllArgsConstructor
public class HttpClient implements IHttpClient {
    private final RestTemplate restTemplate;

    @Override
    public <T, R> T executeRequest(RequestEntity<R> request, Class<T> responseClass) {
        ResponseEntity<T> response = restTemplate.exchange(request, responseClass);
        return response.getBody();
    }

    @Override
    public <T, R> Map<String, T> executeMapRequest(RequestEntity<R> request, ParameterizedTypeReference<Map<String, T>> parameterizedTypeReference) {
        ResponseEntity<Map<String, T>> response = restTemplate.exchange(request, parameterizedTypeReference);
        return response.getBody();
    }

    @Override
    public <T, R> List<T> executeListRequest(RequestEntity<R> request, ParameterizedTypeReference<List<T>> parameterizedTypeReference) {
        ResponseEntity<List<T>> response = restTemplate.exchange(request, parameterizedTypeReference);
        return response.getBody();
    }


}
