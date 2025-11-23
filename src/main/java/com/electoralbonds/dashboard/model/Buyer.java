package com.electoralbonds.dashboard.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Data
@EqualsAndHashCode(callSuper = false)
@SuperBuilder
@NoArgsConstructor
public class Buyer extends Bond{

    @Id
    private Long id;

    /**
     * Reference Number
     */
    private String urn;

    private String journalDate;

    private String dateOfPurchase;

    private String dateOfExpiry;

    private String nameOfPurchaser;

    private String issueBranchCode;

    private String issueTeller;

    private String status;
}
