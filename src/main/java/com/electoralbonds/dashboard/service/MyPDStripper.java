package com.electoralbonds.dashboard.service;

import org.apache.pdfbox.text.PDFTextStripper;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

public class MyPDStripper extends PDFTextStripper {
    /**
     * Instantiate a new PDFTextStripper object.
     *
     * @throws IOException If there is an error loading the properties.
     */
    public MyPDStripper() throws IOException {
    }

    @Override
    public Writer getOutput() {
        return output;
    }

    public void setOutputWriter() {
        this.output = new StringWriter();
    }
}