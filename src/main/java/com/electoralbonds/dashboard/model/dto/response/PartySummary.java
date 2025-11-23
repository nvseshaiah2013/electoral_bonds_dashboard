package com.electoralbonds.dashboard.model.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PartySummary {

    private String nameOfParty;

    private List<BondSummary> bonds;

    private Long amount;
}