package com.crewmeister.cmcodingchallenge.provider.csv;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import com.crewmeister.cmcodingchallenge.provider.model.ParsedCurrencyData;
import com.crewmeister.cmcodingchallenge.provider.model.ParsedRateData;

import java.net.URISyntaxException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BundesbankDataProvider {

    private final BundesbankCsvParser parser;

    public List<ParsedCurrencyData> loadAllCurrencyMetadata() {
        List<ParsedCurrencyData> result = new ArrayList<>();
        try {
            Path folder = Paths.get(getClass().getResource("/data").toURI());
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder, "*.csv")) {
                for (Path file : stream) {
                    ParsedCurrencyData parsed = parser.parseCurrencyMetadata(file);
                    if (parsed != null) {
                        result.add(parsed);
                    }
                }
            }
        } catch (URISyntaxException | java.io.IOException e) {
            log.error("Failed to scan data folder", e);
        }
        return result;
    }

    public List<ParsedRateData> loadAllRates() {
    List<ParsedRateData> allRates = new ArrayList<>();
        try {
            Path folder = Paths.get(getClass().getResource("/data").toURI());
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder, "*.csv")) {
                for (Path file : stream) {
                    List<ParsedRateData> parsedRates = parser.parseRates(file);
                    allRates.addAll(parsedRates);
                }
            }
        } catch (Exception e) {
            log.error("Failed to scan data folder for rates", e);
        }
        return allRates;
    }

}
