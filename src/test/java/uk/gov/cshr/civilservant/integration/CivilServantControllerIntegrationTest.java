package uk.gov.cshr.civilservant.integration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.transaction.annotation.Transactional;
import uk.gov.cshr.civilservant.config.IntegrationTestUserConfig;
import uk.gov.cshr.civilservant.service.identity.IdentityDTO;
import uk.gov.cshr.civilservant.utils.CustomAuthentication;

import java.util.Collections;
import java.util.HashSet;

import static org.hamcrest.Matchers.equalTo;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static uk.gov.cshr.civilservant.utils.apiStubs.IdentityServiceStub.stubGetIdentityWithUid;
import static uk.gov.cshr.civilservant.utils.apiStubs.IdentityServiceStub.stubPostClientToken;

@SpringBootTest(classes = IntegrationTestUserConfig.class)
@AutoConfigureMockMvc
@Transactional
public class CivilServantControllerIntegrationTest extends BaseIntegrationTest {
    private final Authentication learner = new CustomAuthentication(Collections.singletonList(new SimpleGrantedAuthority("LEARNER")), "learner");
    private final Authentication civilServant1010 = new CustomAuthentication(Collections.singletonList(new SimpleGrantedAuthority("LEARNER")), "learner-with-other-orgs");

    @Test
    public void shouldGetACivilServantWithUid() throws Exception {
        mockMvc.perform(
                        get("/civilServants/resource/learner")
                                .accept(APPLICATION_JSON)
                                .with(authentication(learner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName", equalTo("Learner")))
                .andExpect(jsonPath("$.organisationalUnit.id", equalTo(2)))
                .andExpect(jsonPath("$.grade.id", equalTo(1)))
                .andExpect(jsonPath("$.profession.id", equalTo(1)))
                .andExpect(jsonPath("$.identity.uid", equalTo("learner")));

    }

    @Test
    public void shouldGetCurrentCivilServant() throws Exception {
        mockMvc.perform(
                        get("/civilServants/me")
                                .accept(APPLICATION_JSON)
                                .with(authentication(learner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName", equalTo("Learner")))
                .andExpect(jsonPath("$.organisationalUnit.id", equalTo(2)))
                .andExpect(jsonPath("$.grade.id", equalTo(1)))
                .andExpect(jsonPath("$.profession.id", equalTo(1)))
                .andExpect(jsonPath("$.otherOrganisationalUnits.length()", equalTo(1)))
                .andExpect(jsonPath("$.identity.uid", equalTo("learner")));

    }

    @Test
    public void shouldThrowExceptionWhenUpdatingCivilServantToIncorrectOrganisation() throws Exception {
        stubPostClientToken();
        stubGetIdentityWithUid("learner", new IdentityDTO(
                "learner", "learner@domain.com", new HashSet<>(Collections.singletonList("LEARNER"))
        ));
        mockMvc.perform(
                        patch("/civilServants/me/organisationalUnit")
                                .accept(APPLICATION_JSON)
                                .contentType(APPLICATION_JSON)
                                .with(authentication(learner))
                                .with(csrf())
                                .content("{\"organisationalUnitId\": 1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]", equalTo("User domain 'domain.com' does not exist on organisation '1' or any associated agency tokens")))
                .andExpect(jsonPath("$.apiErrorCode.code", equalTo("CS001")))
                .andExpect(jsonPath("$.apiErrorCode.description", equalTo("Civil servant email domain does not match organisation")));

    }

    @Test
    public void shouldReturnFullCivilServantProfile() throws Exception {
        stubPostClientToken();
        stubGetIdentityWithUid("learner", new IdentityDTO(
                "learner", "learner@domain.com", new HashSet<>(Collections.singletonList("LEARNER"))
        ));
        stubGetIdentityWithUid("manager", new IdentityDTO(
                "manager", "manager@domain.com", new HashSet<>(Collections.singletonList("LEARNER"))
        ));
        mockMvc.perform(
                        get("/civilServants/resource/learner/profile")
                                .accept(APPLICATION_JSON)
                                .contentType(APPLICATION_JSON)
                                .with(authentication(learner)))
                .andExpect(status().is2xxSuccessful())
                .andDo(mvcResult -> System.out.println(mvcResult.getResponse().getContentAsString()))
                .andExpect(jsonPath("$.fullName", equalTo("Learner")))
                .andExpect(jsonPath("$.email", equalTo("learner@domain.com")))
                .andExpect(jsonPath("$.uid", equalTo("learner")))
                .andExpect(jsonPath("$.grade.name", equalTo("Administrative assistant")))
                .andExpect(jsonPath("$.profession.name", equalTo("Analysis")))
                .andExpect(jsonPath("$.organisationalUnit.name", equalTo("Department of Health & Social Care")))
                .andExpect(jsonPath("$.otherAreasOfWork[0].name", equalTo("Commercial")))
                .andExpect(jsonPath("$.interests[0].name", equalTo("Contract management")))
                .andExpect(jsonPath("$.lineManagerName", equalTo("Manager")))
                .andExpect(jsonPath("$.lineManagerEmail", equalTo("manager@domain.com")));

    }

    @Test
    public void shouldUpdateRestrictedCivilServantsOrganisation() throws Exception {
        stubPostClientToken();
        stubGetIdentityWithUid("learner", new IdentityDTO(
                "learner", "learner@cabinetoffice.gov.uk", new HashSet<>(Collections.singletonList("LEARNER"))
        ));
        mockMvc.perform(
                        patch("/civilServants/me/organisationalUnit")
                                .accept(APPLICATION_JSON)
                                .contentType(APPLICATION_JSON)
                                .with(authentication(learner))
                                .with(csrf())
                                .content("{\"organisationalUnitId\": 2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organisationalUnit.id", equalTo(2)));

    }

    @Test
    public void shouldUpdateRestrictedCivilServantsOrganisationCaseInsensitive() throws Exception {
        stubPostClientToken();
        stubGetIdentityWithUid("learner", new IdentityDTO(
                "learner", "learner@CABINETOFFICE.gov.uk", new HashSet<>(Collections.singletonList("LEARNER"))
        ));
        mockMvc.perform(
                        patch("/civilServants/me/organisationalUnit")
                                .accept(APPLICATION_JSON)
                                .contentType(APPLICATION_JSON)
                                .with(authentication(learner))
                                .with(csrf())
                                .content("{\"organisationalUnitId\": 2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organisationalUnit.id", equalTo(2)));

    }

    @Test
    public void shouldUpdateRestrictedCivilServantsAgencyOrganisation() throws Exception {
        stubPostClientToken();
        stubGetIdentityWithUid("learner", new IdentityDTO(
                "learner", "learner@mydomain.com", new HashSet<>(Collections.singletonList("LEARNER"))
        ));
        mockMvc.perform(
                        patch("/civilServants/me/organisationalUnit")
                                .accept(APPLICATION_JSON)
                                .contentType(APPLICATION_JSON)
                                .with(authentication(learner))
                                .with(csrf())
                                .content("{\"organisationalUnitId\": 1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organisationalUnit.id", equalTo(1)));

    }

    @Test
    public void shouldUpdateUnrestrictedCivilServantsOrganisation() throws Exception {
        stubPostClientToken();
        stubGetIdentityWithUid("learner", new IdentityDTO(
                "learner", "learner@cabinetoffice.gov.uk", new HashSet<>(Collections.singletonList("UNRESTRICTED_ORGANISATION"))
        ));
        mockMvc.perform(
                        patch("/civilServants/me/organisationalUnit")
                                .accept(APPLICATION_JSON)
                                .contentType(APPLICATION_JSON)
                                .with(authentication(learner))
                                .with(csrf())
                                .content("{\"organisationalUnitId\": 2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organisationalUnit.id", equalTo(2)));
    }

    @Test
    public void shouldUpdateCivilServantOtherOrganisation() throws Exception {
        stubPostClientToken();
        stubGetIdentityWithUid("learner", new IdentityDTO(
                "learner-with-other-orgs", "learner-other-orgs@cabinetoffice.gov.uk", new HashSet<>(Collections.singletonList("LEARNER"))
        ));
        mockMvc.perform(
                        patch("/civilServants/me/organisationalUnit")
                                .accept(APPLICATION_JSON)
                                .contentType(APPLICATION_JSON)
                                .with(authentication(learner))
                                .with(csrf())
                                .content("{\"organisationalUnitId\": 4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organisationalUnit.id", equalTo(4)));
    }

    @Test
    public void testCivilServantsOtherOrganisationalUnitsGetEndpointReturnsArrayOfTwoOrganisationalUnits() throws Exception {
        mockMvc.perform(
                get("/civilServants/1010/otherOrganisationalUnits")
                        .accept(APPLICATION_JSON)
                        .contentType(APPLICATION_JSON)
                        .with(authentication(civilServant1010)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.organisationalUnits.length()", equalTo(2)));
    }

    @Test
    public void testCivilServantsPatchEndpointPerformsOrgUnitPatch() throws Exception {
        mockMvc.perform(
                        patch("/civilServants/1010")
                                .accept(APPLICATION_JSON)
                                .contentType(APPLICATION_JSON)
                                .with(authentication(civilServant1010))
                                .with(csrf())
                                .content("{\"otherOrganisationalUnits\": [\"/organisationalUnits/15\", \"/organisationalUnits/16\"]}"))
                .andExpect(status().isOk());
    }

    @Test
    public void testCivilServantsPatchMe() throws Exception {
        mockMvc.perform(
                        patch("/civilServants/me")
                                .accept(APPLICATION_JSON)
                                .contentType(APPLICATION_JSON)
                                .with(authentication(civilServant1010))
                                .with(csrf())
                                .content("{\"otherAreasOfWork\": [\"/professions/15\", \"/professions/16\"]}"))
                .andExpect(status().isOk());
    }

    @Test
    public void testCivilServantsUids() throws Exception {
        mockMvc.perform(
                        get("/civilServants/uids")
                                .param("organisationId", "2")
                                .accept(APPLICATION_JSON)
                                .with(authentication(civilServant1010))
                                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                      {
                          "content": [
                              "learner",
                              "manager",
                              "learner-with-other-orgs",
                              "skills-1",
                              "skills-2",
                              "skills-3",
                              "skills-5",
                              "skills-6"
                          ],
                          "totalElements": 8,
                          "totalPages": 1,
                          "page": 0,
                          "size": 20,
                          "sort": []
                      }
                    """));
    }
}
