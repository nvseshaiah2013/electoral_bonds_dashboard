package com.electoralbonds.dashboard.resource;

import com.electoralbonds.dashboard.model.Buyer;
import com.electoralbonds.dashboard.model.Redeemer;
import com.electoralbonds.dashboard.model.dto.response.CompanySummary;
import com.electoralbonds.dashboard.model.dto.response.PartySummary;
import com.electoralbonds.dashboard.service.ElectoralBondReaderService;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@Log4j2
public class ElectoralBondResource {

    private final ElectoralBondReaderService service;

    public ElectoralBondResource(ElectoralBondReaderService service) {
        this.service = service;
    }

    @GetMapping("/read-buyers")
    public ResponseEntity<List<Buyer>> getBuyers() {
        log.info("Fetching list of buyers of bonds");
        return ResponseEntity.ok(service.getBuyersList());
    }

    @GetMapping("/read-redeemers")
    public ResponseEntity<List<Redeemer>> getRedeemers() {
        log.info("Fetching list of redeemers of bonds");
        return ResponseEntity.ok(service.getRedeemersList());
    }

    @GetMapping("/companies")
    public ResponseEntity<Set<String>> getCompanies() {
        log.info("Fetching list of companies");
        return ResponseEntity.ok(service.getCompanies());
    }

    @GetMapping("/parties")
    public ResponseEntity<Set<String>> getParties() {
        log.info("Fetching list of parties");
        return ResponseEntity.ok(service.getParties());
    }

    @GetMapping("/companies/")
    public ResponseEntity<List<Buyer>> getBondsByCompanies(@RequestParam("companyName") String companyName) {
        log.info("Fetching list of bonds bought by companies");
        return ResponseEntity.ok(service.getBondsByCompanyName(companyName));
    }

    @GetMapping("/parties/")
    public ResponseEntity<List<Redeemer>> getBondsByParties(@RequestParam("partyName") String partyName) {
        log.info("Fetching list of bonds redeemed by parties");
        return ResponseEntity.ok(service.getBondsByPartyName(partyName));
    }

    @GetMapping("/companies-summary/")
    public ResponseEntity<CompanySummary> getCompaniesSummary(@RequestParam("companyName") String companyName) {
        log.info("Fetching list of bonds bought by companies");
        return ResponseEntity.ok(service.getCompanyBondSummary(companyName));
    }

    @GetMapping("/parties-summary/")
    public ResponseEntity<PartySummary> getPartiesSummary(@RequestParam("partyName") String partyName) {
        log.info("Fetching list of bonds redeemed by parties");
        return ResponseEntity.ok(service.getPartyBondSummary(partyName));
    }
}
