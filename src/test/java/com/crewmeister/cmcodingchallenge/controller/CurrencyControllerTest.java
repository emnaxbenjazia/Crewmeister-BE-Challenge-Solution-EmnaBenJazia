package com.crewmeister.cmcodingchallenge.controller;

import com.crewmeister.cmcodingchallenge.dto.CurrencyDto;
import com.crewmeister.cmcodingchallenge.dto.CurrencyRateDto;
import com.crewmeister.cmcodingchallenge.exception.GlobalExceptionHandler;
import com.crewmeister.cmcodingchallenge.service.CurrencyRateService;
import com.crewmeister.cmcodingchallenge.service.CurrencyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = CurrencyController.class)
@Import(GlobalExceptionHandler.class)
class CurrencyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CurrencyService currencyService;

    @MockBean
    private CurrencyRateService currencyRateService;


    @Test
    void getCurrencies_shouldReturnListOfCurrencies() throws Exception {
        List<CurrencyDto> currencies = List.of(
                new CurrencyDto("USD", "US Dollar"),
                new CurrencyDto("EUR", "Euro")
        );

        when(currencyService.listCurrencies()).thenReturn(currencies);

        mockMvc.perform(get("/api/currencies"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].code").value("USD"))
                .andExpect(jsonPath("$[0].description").value("US Dollar"))
                .andExpect(jsonPath("$[1].code").value("EUR"));
    }

    @Test
    void getRatesByDate_shouldReturnListOfRates() throws Exception {
        LocalDate date = LocalDate.of(2025, 10, 20);
        List<CurrencyRateDto> rates = List.of(
                CurrencyRateDto.builder()
                        .currencyCode("USD")
                        .date(date)
                        .convRate(new BigDecimal("1.0850"))
                        .build(),
                CurrencyRateDto.builder()
                        .currencyCode("EUR")
                        .date(date)
                        .convRate(BigDecimal.ONE)
                        .build()
        );

        when(currencyRateService.getRatesByDate(date)).thenReturn(rates);

        mockMvc.perform(get("/api/rates")
                        .param("date", "2025-10-20"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].currencyCode").value("USD"))
                .andExpect(jsonPath("$[0].convRate").value(1.0850))
                .andExpect(jsonPath("$[1].currencyCode").value("EUR"))
                .andExpect(jsonPath("$[1].convRate").value(1.0));
    }

    @Test
    void getAllRates_shouldReturnAllRates() throws Exception {
        Pageable pageable = PageRequest.of(0, 20);
        Page<CurrencyRateDto> allRates = new PageImpl<>(List.of(
                CurrencyRateDto.builder()
                        .currencyCode("USD")
                        .date(LocalDate.of(2025, 10, 20))
                        .convRate(new BigDecimal("1.0850"))
                        .build(),
                CurrencyRateDto.builder()
                        .currencyCode("GBP")
                        .date(LocalDate.of(2025, 10, 20))
                        .convRate(new BigDecimal("0.8600"))
                        .build()
        ));

        when(currencyRateService.getAllRates(pageable)).thenReturn(allRates);

        mockMvc.perform(get("/api/rates/all"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].currencyCode").value("USD"))
                .andExpect(jsonPath("$.content[1].currencyCode").value("GBP"));
    }



    @Test
    void getRateByCurrency_shouldReturnSingleRate() throws Exception {
        LocalDate date = LocalDate.of(2025, 10, 20);
        CurrencyRateDto dto = CurrencyRateDto.builder()
                .currencyCode("USD")
                .date(date)
                .convRate(new BigDecimal("1.0850"))
                .build();

        when(currencyRateService.getRateByDate(eq("USD"), any(LocalDate.class)))
                .thenReturn(dto);

        mockMvc.perform(get("/api/rates/USD").param("date", "2025-10-20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currencyCode").value("USD"))
                .andExpect(jsonPath("$.convRate").value(1.0850));
    }


    @Test
    void convert_shouldReturnConvertedAmount() throws Exception {
        when(currencyRateService.convert(eq("USD"), eq("EUR"), eq(new BigDecimal("10")), any()))
                .thenReturn(new BigDecimal("11.0"));

        mockMvc.perform(get("/api/convert")
                        .param("from", "USD")
                        .param("to", "EUR")
                        .param("amount", "10"))
                .andExpect(status().isOk())
                .andExpect(content().string("11.0"));
    }


    @Test
    void getCurrencies_shouldReturn404_whenServiceThrowsNotFound() throws Exception {
        when(currencyService.listCurrencies()).thenThrow(new com.crewmeister.cmcodingchallenge.exception.NotFoundException("No currencies found"));

        mockMvc.perform(get("/api/currencies"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("No currencies found"));
    }
}
