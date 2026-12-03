package uk.gov.cshr.civilservant.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import uk.gov.cshr.civilservant.client.IHttpClient;
import uk.gov.cshr.civilservant.client.identity.IIdentityClient;
import uk.gov.cshr.civilservant.client.identity.oauth.OAuthClient;
import uk.gov.cshr.civilservant.dto.IdentityAgencyResponseDTO;
import uk.gov.cshr.civilservant.exception.CSRSApplicationException;
import uk.gov.cshr.civilservant.exception.TokenDoesNotExistException;
import uk.gov.cshr.civilservant.repository.IdentityRepository;
import uk.gov.cshr.civilservant.service.identity.IdentityDTO;
import uk.gov.cshr.civilservant.service.identity.IdentityService;
import uk.gov.cshr.civilservant.service.identity.model.AgencyTokenCapacityUsed;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class IdentityServiceTest {

    private static final String USER_UID = "myuseruid";

    private static final String IDENTITY_API_URL = "http://localhost/identity";
    private String MAP_FOR_UIDS_URL = "http://localhost:8080/api/api/identities";

    private String AGENCY_TOKEN_URL = "http://localhost:8080/agency/{agencyTokenUid}";

    private String IDENTITY_AGENCY_TOKEN_URL = "http://localhost:8080/identity/agency/";

    private IdentityService identityService;

    private String EXPECTED_AGENCY_TOKEN_URL = "http://localhost:8080/agency/123";

    private String EXPECTED_GET_AGENCY_TOKEN_UID_URL = "http://localhost:8080/identity/agency/" + USER_UID;

    @Mock
    private RestClient restClient;

    @Mock
    private IHttpClient httpClient;

    @Mock
    private RestClient.RequestHeadersUriSpec requestHeadersUriSpec;
    @Mock
    private RestClient.ResponseSpec responseSpec;

    @Mock
    private IdentityRepository identityRepository;

    @Mock
    private RestClient.RequestHeadersSpec<?> requestHeadersSpec;

    @Mock
    private OAuthClient oAuthClient;

    @Mock
    private IIdentityClient identityClient;

    @Captor
    private ArgumentCaptor<String> uriArgumentCaptor;

    @Captor
    private ArgumentCaptor<String> identityAgencyUrlArgumentCaptor;

    @BeforeEach
    public void setup() {
        identityService = new IdentityService(identityRepository, oAuthClient, identityClient);
    }

    @Test
    public void testFindByEmailShouldReturnIdentityDTORetrievedFromIdentityClient() {
        // Arrange:
        String email = "user@domain.com";

        IdentityDTO expected = new IdentityDTO();
        expected.setUid("uid");
        expected.setUsername(email);

        when(identityClient.getIdentityByEmail(email)).thenReturn(expected);

        // Act
        IdentityDTO actual = identityService.findByEmail("user@domain.com");

        // Assert
        assertEquals(expected, actual);
    }

    @Test
    public void testFindByEmailReturnsNullIfIdentityClientThrowsHttpClientErrorException() {
        // Arrange:
        when(identityClient.getIdentityByEmail("user@domain.com")).thenThrow(HttpClientErrorException.class);

        // Act:
        IdentityDTO actualIdentity = identityService.findByEmail("user@domain.com");

        // Assert:
        assertNull(actualIdentity);
    }

    @Test
    public void testGetSpacesUsedForAgencyTokenReturns100IfIdentityClientCapacityUsedIs100() throws CSRSApplicationException {
        // Assemble:
        int expectedCapacity = 100;
        String agencyTokenUid = "agency-uid";

        AgencyTokenCapacityUsed agencyTokenCapacityUsed = new AgencyTokenCapacityUsed();
        agencyTokenCapacityUsed.capacityUsed = 100;
        when(identityClient.getSpacesUsedForAgencyToken("agency-uid")).thenReturn(agencyTokenCapacityUsed);

        // Act:
        int actual = identityService.getSpacesUsedForAgencyToken(agencyTokenUid);

        // Assert:
        assertEquals(expectedCapacity, actual);
    }

    @Test
    public void testGetSpacesUsedForAgencyTokenShouldThrowTokenDoesNotExistExceptionIfIdentityClientThrowsHttpClientErrorExceptionWithStatusNotFound() {
        // Assemble:
        HttpClientErrorException httpClientErrorException = new HttpClientErrorException(HttpStatus.NOT_FOUND);
        when(identityClient.getSpacesUsedForAgencyToken("uid")).thenThrow(httpClientErrorException);

        // Act and Assert:
        assertThrows(
                TokenDoesNotExistException.class,
                () -> identityService.getSpacesUsedForAgencyToken("uid")
        );
    }

    @Test
    public void testGetSpacesUsedForAgencyTokenShouldThrowCSRSApplicationExceptionIfIdentityClientThrowsHttpClientErrorException() {
        // Assemble:
        HttpClientErrorException httpClientErrorException = new HttpClientErrorException(HttpStatus.INTERNAL_SERVER_ERROR);
        when(identityClient.getSpacesUsedForAgencyToken("uid")).thenThrow(httpClientErrorException);

        // Act and Assert:
        assertThrows(
                CSRSApplicationException.class,
                () -> identityService.getSpacesUsedForAgencyToken("uid")
        );
    }

    @Test
    public void testGetAgencyTokenUidReturnsTheAgencyUidReturnedByIdentityClient() throws CSRSApplicationException {
        // Assemble:
        String expectedAgencyTokenUid = "agency-token-id";
        IdentityAgencyResponseDTO identityAgencyResponseDTO = new IdentityAgencyResponseDTO();
        identityAgencyResponseDTO.setUid(expectedAgencyTokenUid);

        when(identityClient.getAgencyTokenUid("user-id")).thenReturn(identityAgencyResponseDTO);

        // Act:
        String actualTokenId = identityService.getAgencyTokenUid("user-id").get();

        // Assert:
        assertEquals(expectedAgencyTokenUid, actualTokenId);

    }

    @Test
    public void testGetAgencyTokenUidReturnsAnEmptyOptionalStringIfIdentityClientReturnsNull() throws CSRSApplicationException {
        // Assemble:
        Optional<String> expectedResult = Optional.empty();
        when(identityClient.getAgencyTokenUid("user-id")).thenReturn(null);

        // Act:
        Optional<String> actualResult = identityService.getAgencyTokenUid("user-id");

        // Assert:
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void testGetAgencyTokenUidThrowsCSRSApplicationExceptionIfIdentityClientThrowsException() {
        // Assemble:
        when(identityClient.getAgencyTokenUid("user-id")).thenThrow(RuntimeException.class);

        // Act / Assert:
        assertThrows(
                CSRSApplicationException.class,
                () -> identityService.getAgencyTokenUid("user-id")
        );

    }

    @Test
    public void testRemoveAgencyTokenFromUsersRunsWithoutAnExceptionIfIdentityClientRunSuccessfully() {
        // Assemble:
        doNothing().when(identityClient).deleteAgencyToken("agency-token-id");

        // Act / Assert
        assertDoesNotThrow(() -> identityService.removeAgencyTokenFromUsers("agency-token-id"));
    }

    @Test
    public void testRemoveAgencyTokenFromUsersThrowsCSRSApplicationExceptionIfIdentityClientThrowsHttpClientErrorException() {
        // Assemble:
        doThrow(HttpClientErrorException.class).when(identityClient).deleteAgencyToken("agency-token-id");

        // Act / Assert
        assertThrows(CSRSApplicationException.class, () -> identityService.removeAgencyTokenFromUsers("agency-token-id"));
    }

    @Test
    public void testRemoveAgencyTokenFromUsersThrowsCSRSApplicationExceptionIfIdentityClientThrowsHttpServerErrorException() {
        // Assemble:
        doThrow(HttpServerErrorException.class).when(identityClient).deleteAgencyToken("agency-token-id");

        // Act / Assert
        assertThrows(CSRSApplicationException.class, () -> identityService.removeAgencyTokenFromUsers("agency-token-id"));
    }

    @Test
    public void testRemoveAgencyTokenFromUsersThrowsCSRSApplicationExceptionIfIdentityClientThrowsGeneralException() {
        // Assemble:
        doThrow(RuntimeException.class).when(identityClient).deleteAgencyToken("agency-token-id");

        // Act / Assert
        assertThrows(CSRSApplicationException.class, () -> identityService.removeAgencyTokenFromUsers("agency-token-id"));
    }

}
