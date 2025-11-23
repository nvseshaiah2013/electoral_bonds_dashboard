package com.electoralbonds.dashboard.strategy;

import com.electoralbonds.dashboard.constants.Constants;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public class RedeemerReaderStrategy implements ReaderStrategy{

    @Value("${redeemer.startPage}")
    private int startPage;

    @Value("${redeemer.endPage}")
    private int endPage;

    @Value("${redeemer.startIdx}")
    private int startIdx;

    @Value("${redeemer.filePath}")
    private String filePath;

    @Override
    public String getType() {
        return Constants.REDEEMER;
    }
}
