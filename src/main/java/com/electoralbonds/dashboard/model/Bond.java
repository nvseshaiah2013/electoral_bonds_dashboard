package com.electoralbonds.dashboard.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@NoArgsConstructor
@Getter
public class Bond {

    /**
     * Serial Number
     */
    private Long srNo;

    private String prefix;

    private String bondNumber;

    private Denomination denomination;

}
