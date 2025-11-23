package com.electoralbonds.dashboard.strategy;

import com.electoralbonds.dashboard.constants.Constants;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public class BuyerReaderStrategy implements ReaderStrategy{

    @Value("${buyer.startPage}")
    private int startPage;

    @Value("${buyer.endPage}")
    private int endPage;

    @Value("${buyer.startIdx}")
    private int startIdx;

    @Value("${buyer.filePath}")
    private String filePath;

    @Override
    public String getType() {
        return Constants.BUYER;
    }
}
