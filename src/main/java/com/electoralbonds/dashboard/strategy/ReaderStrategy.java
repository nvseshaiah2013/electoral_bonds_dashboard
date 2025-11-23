package com.electoralbonds.dashboard.strategy;

public interface ReaderStrategy {

    int getStartIdx();

    int getStartPage();

    int getEndPage();

    String getFilePath();

    String getType();
}
