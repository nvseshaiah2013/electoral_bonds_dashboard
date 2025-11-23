package com.electoralbonds.dashboard.service;

import com.electoralbonds.dashboard.model.Buyer;
import com.electoralbonds.dashboard.model.Redeemer;
import com.electoralbonds.dashboard.model.dto.response.CompanySummary;
import com.electoralbonds.dashboard.model.dto.response.PartySummary;

import java.util.List;
import java.util.Set;

public interface ElectoralBondReaderService {

    List<Buyer> getBuyersList();

    List<Redeemer> getRedeemersList();

    Set<String> getParties();

    Set<String> getCompanies();

    List<Buyer> getBondsByCompanyName(String companyName);

    List<Redeemer> getBondsByPartyName(String partyName);

    PartySummary getPartyBondSummary(String partyName);

    CompanySummary getCompanyBondSummary(String companyName);
}