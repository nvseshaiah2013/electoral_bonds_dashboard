package com.electoralbonds.dashboard.service;

import com.electoralbonds.dashboard.constants.Constants;
import com.electoralbonds.dashboard.model.Bond;
import com.electoralbonds.dashboard.model.Buyer;
import com.electoralbonds.dashboard.model.Denomination;
import com.electoralbonds.dashboard.model.Redeemer;
import com.electoralbonds.dashboard.model.dto.response.BondSummary;
import com.electoralbonds.dashboard.model.dto.response.CompanySummary;
import com.electoralbonds.dashboard.model.dto.response.PartySummary;
import com.electoralbonds.dashboard.strategy.ReaderStrategy;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Log4j2
@Getter
public class ElectoralBondReaderServiceImpl implements ElectoralBondReaderService {

    private final List<Buyer> buyersList = new ArrayList<>();

    private final List<Redeemer> redeemersList = new ArrayList<>();

    private final Set<String> companies = new HashSet<>();

    private final Set<String> parties = new HashSet<>();

    private final Map<String, List<Buyer>> bondNo2Buyer = new HashMap<>();

    private final Map<String, List<Redeemer>> bondNo2Redeemer = new HashMap<>();

    @Qualifier("buyerReaderStrategy")
    @Autowired
    private ReaderStrategy buyerReaderStrategy;

    @Qualifier("redeemerReaderStrategy")
    @Autowired
    private ReaderStrategy redeemerReaderStrategy;

    @PostConstruct
    public void init() {
        read(buyerReaderStrategy);
        read(redeemerReaderStrategy);
        buildMap();
    }

    private void read(ReaderStrategy strategy) {
        File file = new File(strategy.getFilePath());
        List<Bond> list = new ArrayList<>();
        try (PDDocument document = PDDocument.load(file)) {
            for (var page : document.getPages()) {
                MyPDStripper stripper = new MyPDStripper();
                stripper.setStartPage(strategy.getStartPage());
                stripper.setEndPage(strategy.getEndPage());
                stripper.setOutputWriter();
                stripper.processPage(page);
                String[] lines = stripper.getOutput().toString().split("\\n");
                for (int i = strategy.getStartIdx(); i < lines.length - 1; i++) {
                    if (Constants.REDEEMER.equals(strategy.getType())) {
                        list.add(buildRedeemer(lines[i]));
                    } else {
                        list.add(buildBuyer(lines[i]));
                    }
                }
            }
        } catch (IOException e) {
            log.error(e.toString());
            throw new RuntimeException(e);
        }
        if (Constants.BUYER.equals(strategy.getType())) {
            buyersList
                    .addAll(list
                            .stream()
                            .map(bond -> (Buyer) bond)
                            .toList());
            buyersList
                    .forEach(bond -> companies.add(bond.getNameOfPurchaser()));
        }
        if (Constants.REDEEMER.equals(strategy.getType())) {
            redeemersList
                    .addAll(list
                            .stream()
                            .map(bond -> (Redeemer) bond)
                            .toList());
            redeemersList
                    .forEach(bond -> parties.add(bond.getNameOfPoliticalParty()));
        }
    }

    private void buildMap() {
        bondNo2Buyer.putAll(
                buyersList
                        .stream()
                        .collect(Collectors.toMap(Buyer::getBondNumber, a -> new ArrayList<>(List.of(a)), (u, v) -> {
                            u.addAll(v);
                            return u;
                        }))
        );

        bondNo2Redeemer.putAll(
                redeemersList
                        .stream()
                        .collect(Collectors.toMap(Redeemer::getBondNumber, a -> new ArrayList<>(List.of(a)), (u, v) -> {
                            u.addAll(v);
                            return u;
                        }))
        );
    }

    private Buyer buildBuyer(String line) {
        String[] tokens = line.strip().split(" ");
        return Buyer.builder()
                .srNo(Long.valueOf(tokens[0]))
                .urn(tokens[1])
                .journalDate(tokens[2])
                .dateOfPurchase(tokens[3])
                .dateOfExpiry(tokens[4])
                .nameOfPurchaser(extractNameOfPurchaser(tokens).strip())
                .prefix(tokens[tokens.length - 6])
                .bondNumber(tokens[tokens.length - 5])
                .denomination(Denomination.of(tokens[tokens.length - 4]))
                .issueBranchCode(tokens[tokens.length - 3])
                .issueTeller(tokens[tokens.length - 2])
                .status(tokens[tokens.length - 1])
                .build();

    }

    private Redeemer buildRedeemer(String line) {
        String[] tokens = line.strip().split(" ");
        return Redeemer.builder()
                .srNo(Long.valueOf(tokens[0]))
                .dateOfEncashment(tokens[1])
                .nameOfPoliticalParty(extractNameOfParty(tokens).strip())
                .accNoOfParty(tokens[tokens.length - 6])
                .prefix(tokens[tokens.length - 5])
                .bondNumber(tokens[tokens.length - 4])
                .denomination(Denomination.of(tokens[tokens.length - 3]))
                .payBranchCode(tokens[tokens.length - 2])
                .payTeller(tokens[tokens.length - 1])
                .build();
    }

    private String extractNameOfParty(String[] tokens) {
        StringBuilder sb = new StringBuilder();
        for (int i = 2; i < tokens.length - 6; ++i) {
            sb.append(tokens[i]).append(" ");
        }
        return sb.toString();
    }

    private String extractNameOfPurchaser(String[] tokens) {
        StringBuilder sb = new StringBuilder();
        for (int i = 5; i < tokens.length - 6; ++i) {
            sb.append(tokens[i]).append(" ");
        }
        return sb.toString();
    }


    @Override
    public List<Buyer> getBondsByCompanyName(String companyName) {
        log.info("Fetching the list of bonds bought by company : {}", companyName);
        return buyersList
                .stream()
                .filter(bond -> Objects.equals(companyName, bond.getNameOfPurchaser()))
                .toList();
    }

    @Override
    public List<Redeemer> getBondsByPartyName(String partyName) {
        log.info("Fetching the list of bonds redeemed by party : {}", partyName);
        return redeemersList
                .stream()
                .filter(bond -> Objects.equals(partyName, bond.getNameOfPoliticalParty()))
                .toList();
    }

    @Override
    public PartySummary getPartyBondSummary(String partyName) {
        List<BondSummary> bonds = new ArrayList<>();
        for (Redeemer redeemer: redeemersList) {
            if (Objects.equals(partyName, redeemer.getNameOfPoliticalParty())) {
                var buyer = bondNo2Buyer.get(redeemer.getBondNumber());
                if (null != buyer) {
                    var summaries = buyer
                            .stream()
                            .map(summary -> BondSummary.builder()
                                    .denomination(summary.getDenomination())
                                    .nameOfBuyer(summary.getNameOfPurchaser())
                                    .dateOfRedemption(redeemer.getDateOfEncashment())
                                    .dateOfPurchase(summary.getDateOfPurchase())
                                    .urn(summary.getUrn())
                                    .bondNumber(summary.getBondNumber())
                                    .nameOfRedeemer(redeemer.getNameOfPoliticalParty())
                                    .build())
                            .toList();
                    bonds.addAll(summaries);
                } else {
                    bonds.add(
                            BondSummary.builder()
                                    .denomination(redeemer.getDenomination())
                                    .nameOfRedeemer(partyName)
                                    .bondNumber(redeemer.getBondNumber())
                                    .nameOfBuyer("DATA_MISSING")
                                    .dateOfRedemption(redeemer.getDateOfEncashment())
                                    .build()
                    );
                }
            }
        }
        Long amount = 0L;
        for (BondSummary summary: bonds) {
            amount += summary.getDenomination().getValue();
        }
        return PartySummary.builder()
                .nameOfParty(partyName)
                .bonds(bonds)
                .amount(amount)
                .build();
    }

    @Override
    public CompanySummary getCompanyBondSummary(String companyName) {
        List<BondSummary> bonds = new ArrayList<>();
        for (Buyer buyer: buyersList) {
            if (Objects.equals(companyName, buyer.getNameOfPurchaser())) {
                var redeemer = bondNo2Redeemer.get(buyer.getBondNumber());
                if (null != redeemer) {
                    var summaries = redeemer
                            .stream()
                            .map(summary -> BondSummary.builder()
                                    .denomination(summary.getDenomination())
                                    .nameOfBuyer(buyer.getNameOfPurchaser())
                                    .dateOfRedemption(summary.getDateOfEncashment())
                                    .dateOfPurchase(buyer.getDateOfPurchase())
                                    .urn(buyer.getUrn())
                                    .bondNumber(summary.getBondNumber())
                                    .nameOfRedeemer(summary.getNameOfPoliticalParty())
                                    .build())
                            .toList();
                    bonds.addAll(summaries);
                } else {
                    bonds.add(
                            BondSummary.builder()
                                    .nameOfRedeemer("DATA_MISSING")
                                    .nameOfBuyer(companyName)
                                    .denomination(buyer.getDenomination())
                                    .dateOfPurchase(buyer.getDateOfPurchase())
                                    .urn(buyer.getUrn())
                                    .bondNumber(buyer.getBondNumber())
                                    .build()
                    );
                }
            }
        }
        Long amount = 0L;
        for (BondSummary summary: bonds) {
            amount += summary.getDenomination().getValue();
        }
        return CompanySummary.builder()
                .nameOfCompany(companyName)
                .bonds(bonds)
                .amount(amount)
                .build();
    }


}