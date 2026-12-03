package uk.gov.cshr.civilservant.client.identity;

import uk.gov.cshr.civilservant.dto.IdentityAgencyResponseDTO;
import uk.gov.cshr.civilservant.service.identity.IdentityDTO;
import uk.gov.cshr.civilservant.service.identity.model.AgencyTokenCapacityUsed;

public interface IIdentityClient {
    public IdentityDTO getIdentityByEmail(String email);
    public IdentityDTO getIdentityByUid(String uid);
    public IdentityAgencyResponseDTO getAgencyTokenUid(String userUid);
    public AgencyTokenCapacityUsed getSpacesUsedForAgencyToken(String uid);
    public void deleteAgencyToken(String uid);
}
