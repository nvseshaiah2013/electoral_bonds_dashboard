package com.electoralbonds.dashboard.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class Redeemer extends Bond{

    @Id
    private Long id;

    private String dateOfEncashment;

    private String nameOfPoliticalParty;

    private String accNoOfParty;

    private String payBranchCode;

    private String payTeller;

}
