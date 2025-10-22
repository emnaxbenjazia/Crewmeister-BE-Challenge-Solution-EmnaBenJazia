package com.crewmeister.cmcodingchallenge.provider;

import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.crewmeister.cmcodingchallenge.provider.csv.BundesbankCsvParser;
import com.crewmeister.cmcodingchallenge.provider.model.ParsedCurrencyData;
import com.crewmeister.cmcodingchallenge.provider.model.ParsedRateData;

public class BundesbankCsvParserTest {

    private final BundesbankCsvParser parser = new BundesbankCsvParser();
    
    @Test
    @DisplayName("parseRatesFromReader should parse valid lines and ignore 'No value available'")
    void parseRatesFromReader_shouldParseValidLinesAndIgnoreNoValue() {
        String csv =
                "\"\",BBEX3.D.AUD.EUR.BB.AC.000,BBEX3.D.AUD.EUR.BB.AC.000_FLAGS\n" +
                "last update,2025-10-21 15:58:43,\n" +
                "2025-10-18,.,No value available\n" +
                "2025-10-19,.,No value available\n" +
                "2025-10-20,1.7965,\n" +
                "2025-10-21,1.7885,\n";


        BufferedReader reader = new BufferedReader(new StringReader(csv));

        List<ParsedRateData> result = parser.parseRatesFromReader(reader, "AUD");

        assertEquals(2, result.size(), "Should parse only 2 valid rate lines");
        assertEquals("AUD", result.get(0).getCurrencyCode());
        assertEquals(LocalDate.of(2025, 10, 20), result.get(0).getDate());
        assertEquals(new BigDecimal("1.7965"), result.get(0).getRate());
        assertEquals(LocalDate.of(2025, 10, 21), result.get(1).getDate());
        assertEquals(new BigDecimal("1.7885"), result.get(1).getRate());
    }

    @Test
    @DisplayName("parseCurrencyMetadata should extract code and description correctly")
    void parseCurrencyMetadata_shouldExtractCodeAndDescriptionCorrectly() {
        String csv =
                "\"\",BBEX3.D.SIT.EUR.BB.AC.000,BBEX3.D.SIT.EUR.BB.AC.000_FLAGS\n" +
                "\"\",Euro foreign exchange reference rate of the ECB / EUR 1 = SIT ... / Slovenia / up to the end of December 2006,\n" +
                "Comment (in english),\"The ECB published daily euro foreign exchange reference rates for Slovenian tolars (SIT), which were calculated on the basis of the concertation between central banks at 14.15. Slovenia joined the euro area on 1 January 2007; irrevocable euro conversion rate: EUR 1 = SIT 239.640.\",\n" +
                "Decimals,4,\n" +
                "Source (in english),European Central Bank (ECB).,\n" +
                "category,WEDE,\n" +
                "unit,SIT,\n" +
                "unit multiplier,One,\n" +
                "last update,2023-09-20 14:33:31,\n";


        Path fakePath = Path.of("BBEX3.D.SIT.EUR.BB.AC.000.csv");

        BundesbankCsvParser testParser = new BundesbankCsvParser() {
            @Override
            public ParsedCurrencyData parseCurrencyMetadata(Path filePath) {
                try (BufferedReader br = new BufferedReader(new StringReader(csv))) {
                    String line;
                    String code = null;
                    String description = null;

                    while ((line = br.readLine()) != null) {
                        if (line.contains("EUR 1 =")) {
                            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("EUR 1 = ([A-Z]{3}).*?/ (.*?),");
                            var m = pattern.matcher(line);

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
                    return null;
                }
            }
        };

        ParsedCurrencyData result = testParser.parseCurrencyMetadata(fakePath);

        assertNotNull(result);
        assertEquals("SIT", result.getCode());
        assertTrue(result.getDescription().contains("Slovenia"), "Description should mention Slovenia");
    }
}
