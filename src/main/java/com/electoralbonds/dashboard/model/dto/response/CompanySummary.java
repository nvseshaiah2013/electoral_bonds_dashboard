package com.electoralbonds.dashboard.model.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CompanySummary {

    private String nameOfCompany;

    private List<BondSummary> bonds;

    private Long amount;
}
