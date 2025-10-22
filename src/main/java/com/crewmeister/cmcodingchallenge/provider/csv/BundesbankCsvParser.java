package com.crewmeister.cmcodingchallenge.provider.csv;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import com.crewmeister.cmcodingchallenge.provider.model.ParsedCurrencyData;
import com.crewmeister.cmcodingchallenge.provider.model.ParsedRateData;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class BundesbankCsvParser {

    private static final Pattern DESC_PATTERN =
            Pattern.compile("EUR 1 = ([A-Z]{3}).*?/ (.*?),");

    public ParsedCurrencyData parseCurrencyMetadata(Path filePath) {
        try (InputStream in = getClass().getResourceAsStream("/data/" + filePath.getFileName());
             BufferedReader br = new BufferedReader(new InputStreamReader(in))) {

            String line;
            String code = null;
            String description = null;

            while ((line = br.readLine()) != null) {
                if (line.contains("EUR 1 =")) {
                    Matcher m = DESC_PATTERN.matcher(line);
                    if (m.find()) {
                        code = m.group(1).trim();
                        description = m.group(2).trim();
                        break;
                    }
                }
                if (line.startsWith("unit,")) {
                    String[] parts = line.split(",");
                    if (parts.length > 1) code = parts[1].trim();
                }
            }

            return new ParsedCurrencyData(code, description);
        } catch (Exception e) {
            log.error("Failed to parse {}", filePath, e);
            return null;
        }
    }

    public List<ParsedRateData> parseRates(Path filePath) {
    List<ParsedRateData> rates = new ArrayList<>();

        try (InputStream in = getClass().getResourceAsStream("/data/" + filePath.getFileName());
            BufferedReader br = new BufferedReader(new InputStreamReader(in))) {

            String line;
            boolean dataSection = false;
            String fileName = filePath.getFileName().toString().replace(".csv", "").trim();
            String code = fileName.replaceAll(".*\\.D\\.([A-Z]{3})\\.EUR.*", "$1");

            while ((line = br.readLine()) != null) {
                if (line == null || line.trim().isEmpty() || line.startsWith("\"\"")) continue;
                if (!dataSection && line.matches("^\\d{4}-\\d{2}-\\d{2}.*")) {
                    dataSection = true;
                }
                if (!dataSection) continue;

                String[] parts = line.split(",");
                if (parts.length < 2) continue;

                String dateStr = parts[0].trim();
                String rateStr = parts[1].trim();

                if (rateStr.equals(".") || rateStr.isEmpty()) continue;

                try {
                    if (!dateStr.matches("^\\d{4}-\\d{2}-\\d{2}$")) continue;
                    LocalDate date = LocalDate.parse(dateStr);
                    BigDecimal rate = new BigDecimal(rateStr);
                    rates.add(new ParsedRateData(code, date, rate));
                } catch (Exception ex) {
                    log.warn("Skipping invalid line in {} -> {}", filePath.getFileName(), line);
                }

            }
        } catch (Exception e) {
            log.error("Failed to parse rates from {}", filePath, e);
        }

        return rates;
    }

    public List<ParsedRateData> parseRatesFromReader(BufferedReader reader, String currencyCode) {
        List<ParsedRateData> rates = new ArrayList<>();

        try {
            String line;
            boolean dataSection = false;

            while ((line = reader.readLine()) != null) {
                line = line.replace("\uFEFF", "").trim();
                if (line.isEmpty()) continue;

                if (!dataSection && line.matches("^\\d{4}-\\d{2}-\\d{2}.*")) {
                    dataSection = true;
                }
                if (!dataSection) continue;

                if (line.startsWith("\"") || line.toLowerCase().startsWith("comment")) continue;

                String[] parts = line.split(",");
                if (parts.length < 2) continue;

                String dateStr = parts[0].trim();
                String rateStr = parts[1].trim();

                if (rateStr.equals(".") || rateStr.isEmpty() || rateStr.equalsIgnoreCase("No value available"))
                    continue;

                try {
                    LocalDate date = LocalDate.parse(dateStr);
                    BigDecimal rate = new BigDecimal(rateStr);
                    rates.add(new ParsedRateData(currencyCode, date, rate));
                } catch (Exception e) {
                    log.warn("Skipping invalid line [{}]: {}", line, e.getMessage());
                }
            }

        } catch (IOException e) {
            log.error("Error reading rates for {}: {}", currencyCode, e.getMessage());
        }

        return rates;
    }


}
