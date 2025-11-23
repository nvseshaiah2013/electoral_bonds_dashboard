package com.electoralbonds.dashboard.model.dto.response;

import com.electoralbonds.dashboard.model.Denomination;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BondSummary {

    private String bondNumber;

    private Denomination denomination;

    private String nameOfBuyer;

    private String nameOfRedeemer;

    private String dateOfPurchase;

    private String dateOfRedemption;

    private String urn;
}
