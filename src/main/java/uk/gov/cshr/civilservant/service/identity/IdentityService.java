package uk.gov.cshr.civilservant.service.identity;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import uk.gov.cshr.civilservant.client.identity.IIdentityClient;
import uk.gov.cshr.civilservant.client.identity.oauth.OAuthClient;
import uk.gov.cshr.civilservant.domain.CivilServant;
import uk.gov.cshr.civilservant.domain.Identity;
import uk.gov.cshr.civilservant.dto.IdentityAgencyResponseDTO;
import uk.gov.cshr.civilservant.exception.CSRSApplicationException;
import uk.gov.cshr.civilservant.exception.TokenDoesNotExistException;
import uk.gov.cshr.civilservant.repository.IdentityRepository;
import uk.gov.cshr.civilservant.service.exception.UserNotFoundException;
import uk.gov.cshr.civilservant.service.identity.model.AgencyTokenCapacityUsed;

import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
public class IdentityService {
    private final IdentityRepository identityRepository;
    private final OAuthClient oAuthClient;
    private final IIdentityClient identityClient;

    @Autowired
    public IdentityService(IdentityRepository identityRepository,
                           OAuthClient oAuthClient,
                           IIdentityClient identityClient) {
        this.identityRepository = identityRepository;
        this.oAuthClient = oAuthClient;
        this.identityClient = identityClient;
    }

    public IdentityDTO findByEmail(String email) {
        IdentityDTO identity;

        try {
             identity = identityClient.getIdentityByEmail(email);
        } catch (HttpClientErrorException http) {
            if (http.getStatusCode() == HttpStatus.NOT_FOUND) {
                return null; // we kind of have to assume 403 is email not found rather than service not there ...
            }
            log.error("Error while fetching identity for email {}", email, http);
            return null;
        }

        return identity;
    }

    public IdentityDTO getIdentity(String uid) {
        try {
            IdentityDTO identity = identityClient.getIdentityByUid(uid);
            return identity;
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return null;
            }
            throw new UserNotFoundException(e);
        }

    }

    public Identity getOrCreateIdentity(String uid) {
                Identity storedIdentity = identityRepository.findByUid(uid)
                .orElseGet(() -> {
                    log.debug("No identity exists for id {}, creating.", uid);
                    Identity savedIdentity = identityRepository.save(new Identity(uid));
                    log.debug("Identity created: {}", savedIdentity);
                    return savedIdentity;
                });
                return storedIdentity;
    }

    public String getEmailAddress(CivilServant civilServant) {

        log.debug("Getting email address for civil servant {}", civilServant);
        IdentityDTO identity = getIdentity(civilServant.getIdentity().getUid());
        if (identity != null) {
            return identity.getUsername();
        }
        return null;
    }

    public Optional<String> getAgencyTokenUid(String userUid) throws CSRSApplicationException {
        log.debug("Getting the agency token uid from identity service");
        try {
            IdentityAgencyResponseDTO agencyTokenUid = identityClient.getAgencyTokenUid(userUid);
            if(agencyTokenUid != null) {
                return Optional.of(agencyTokenUid.getUid());
            }
            else{
                return Optional.empty();
            }
        } catch (Exception e) {
            log.error("Unexpected error calling identity service: get agency token uid", e);
            throw new CSRSApplicationException("Unexpected error calling identity service: get agency token uid", e);
        }

    }

    public int getSpacesUsedForAgencyToken(String uid) throws CSRSApplicationException {
        try {
            AgencyTokenCapacityUsed capacityUsed = identityClient.getSpacesUsedForAgencyToken(uid);
            return Objects.requireNonNull(capacityUsed).capacityUsed;
        } catch (HttpClientErrorException clientError) {
            if(clientError.getStatusCode() == HttpStatus.NOT_FOUND) {
                log.warn("Token for uid " + uid + " does not exist");
                throw new TokenDoesNotExistException(uid);
            } else {
                throw new CSRSApplicationException("Error calling identity service: get Agency Tokens Spaces Used", clientError);
            }
        } catch (HttpServerErrorException serverError) {
            throw new CSRSApplicationException("Server error calling identity service: get Agency Tokens Spaces Used", serverError);

        } catch (Exception e) {
            throw new CSRSApplicationException("Unexpected error calling identity service: get Agency Tokens Spaces Used", e);
        }

    }

    public void removeAgencyTokenFromUsers(String agencyTokenUid) throws CSRSApplicationException {
        log.debug("Removing agency token");

        try {
            identityClient.deleteAgencyToken(agencyTokenUid);
        } catch (HttpClientErrorException clientError) {
            throw new CSRSApplicationException("Error calling identity service: delete agency token", clientError);
        } catch (HttpServerErrorException serverError) {
            throw new CSRSApplicationException("Server error calling identity service: delete agency token", serverError);
        } catch (Exception e) {
            throw new CSRSApplicationException("Unexpected error calling identity service: delete agency token", e);
        }
    }

}
