package uk.gov.cshr.civilservant.client.identity;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.RequestEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;
import uk.gov.cshr.civilservant.client.IHttpClient;
import uk.gov.cshr.civilservant.dto.IdentityAgencyResponseDTO;
import uk.gov.cshr.civilservant.service.identity.IdentityDTO;
import uk.gov.cshr.civilservant.service.identity.model.AgencyTokenCapacityUsed;

@Slf4j
@Component
public class IdentityClient implements IIdentityClient{
    private IHttpClient httpClient;

    @Value("${oauth.serviceUrl")
    private String serviceUrl;

    @Value("${identity.identityAPIUrl}")
    private String identityAPIUrl;

    @Value("${identity.identityAgencyTokenUrl}")
    String identityAgencyTokenUrl;

    @Value("${identity.agencyTokenUrl}")
    String agencyTokenUrl;


    public IdentityClient(@Qualifier("identityHttpClient") IHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    @Override
    public IdentityDTO getIdentityByEmail(String email) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(identityAPIUrl)
                .queryParam("emailAddress", email);

        RequestEntity<Void> request = RequestEntity.get(builder.toUriString()).build();

        return httpClient.executeRequest(request, IdentityDTO.class);
    }

    @Override
    public IdentityDTO getIdentityByUid(String uid) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(identityAPIUrl)
                .queryParam("uid", uid);
        RequestEntity<Void> request = RequestEntity.get(builder.toUriString()).build();
        return httpClient.executeRequest(request, IdentityDTO.class);
    }

    @Override
    public IdentityAgencyResponseDTO getAgencyTokenUid(String userUid) {
        StringBuilder sb = new StringBuilder(identityAgencyTokenUrl);
        sb.append(userUid);
        RequestEntity<Void> request = RequestEntity.get(UriComponentsBuilder.fromUriString(sb.toString()).build().toUri()).build();
        return httpClient.executeRequest(request, IdentityAgencyResponseDTO.class);
    }

    @Override
    public AgencyTokenCapacityUsed getSpacesUsedForAgencyToken(String uid) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(identityAgencyTokenUrl);
        builder.buildAndExpand(uid);

        RequestEntity<Void> request = RequestEntity.get(builder.toUriString()).build();
        AgencyTokenCapacityUsed agencyTokenCapacityUsed = httpClient.executeRequest(request, AgencyTokenCapacityUsed.class);
        return agencyTokenCapacityUsed;
    }

    @Override
    public void deleteAgencyToken(String agencyTokenUid) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(identityAgencyTokenUrl);
        UriComponents url = builder.buildAndExpand(agencyTokenUid);
        RequestEntity<Void> request = RequestEntity.delete(url.toUriString()).build();
        httpClient.executeRequest(request, Void.class);
    }

}
