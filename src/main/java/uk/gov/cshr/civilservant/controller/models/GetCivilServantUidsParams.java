package uk.gov.cshr.civilservant.controller.models;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GetCivilServantUidsParams {

    @NotNull
    @NotEmpty
    private Collection<Long> organisationId;

}
