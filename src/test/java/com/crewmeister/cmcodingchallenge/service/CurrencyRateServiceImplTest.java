package com.crewmeister.cmcodingchallenge.service;

import com.crewmeister.cmcodingchallenge.dto.CurrencyRateDto;
import com.crewmeister.cmcodingchallenge.exception.NotFoundException;
import com.crewmeister.cmcodingchallenge.model.Currency;
import com.crewmeister.cmcodingchallenge.model.CurrencyRate;
import com.crewmeister.cmcodingchallenge.provider.api.BundesbankApiClient;
import com.crewmeister.cmcodingchallenge.provider.model.ParsedRateData;
import com.crewmeister.cmcodingchallenge.repository.CurrencyRateRepository;
import com.crewmeister.cmcodingchallenge.repository.CurrencyRepository;
import com.crewmeister.cmcodingchallenge.service.impl.CurrencyRateServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CurrencyRateServiceImplTest {

    @Mock
    private CurrencyRateRepository rateRepository;

    @Mock
    private CurrencyRepository currencyRepository;

    @Mock
    private MessageSource messageSource;

    @Mock
    private BundesbankApiClient bundesbankApiClient;

    @InjectMocks
    private CurrencyRateServiceImpl service;

    private Currency usd;
    private LocalDate date;

    @BeforeEach
    void setUp() {
        usd = new Currency("USD", "US Dollar");
        date = LocalDate.of(2025, 10, 20);
    }


    @Test
    void ingestRates_shouldSkipExistingRates() {
        ParsedRateData parsed = new ParsedRateData("USD", date, new BigDecimal("1.0850"));

        when(currencyRepository.findById("USD")).thenReturn(Optional.of(usd));
        when(rateRepository.existsByDateAndCurrency_Code(date, "USD")).thenReturn(true);

        service.ingestRates(List.of(parsed));

        verify(rateRepository, never()).save(any(CurrencyRate.class));
    }


    @Test
    void getRateByDate_shouldReturnDto_whenCurrencyAndRateExist() {
        CurrencyRate rate = new CurrencyRate(null, date, usd, new BigDecimal("1.0850"));

        when(currencyRepository.findById("USD")).thenReturn(Optional.of(usd));
        when(rateRepository.findByDateAndCurrency(date, usd)).thenReturn(Optional.of(rate));

        CurrencyRateDto dto = service.getRateByDate("USD", date);

        assertEquals("USD", dto.getCurrencyCode());
        assertEquals(date, dto.getDate());
        assertEquals(new BigDecimal("1.0850"), dto.getConvRate());
    }

    @Test
    void getRateByDate_shouldReturnOneForEur() {
        CurrencyRateDto dto = service.getRateByDate("EUR", date);

        assertEquals("EUR", dto.getCurrencyCode());
        assertEquals(BigDecimal.ONE, dto.getConvRate());
    }

    @Test
    void getRateByDate_shouldThrowNotFound_whenCurrencyMissing() {
        when(currencyRepository.findById("ABC")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.getRateByDate("ABC", date));
    }


    @Test
    void convert_shouldConvertUsdToEur() {
        CurrencyRate usdRate = new CurrencyRate(null, date, usd, new BigDecimal("1.10"));
        when(currencyRepository.findById("USD")).thenReturn(Optional.of(usd));
        when(rateRepository.findByDateAndCurrency(date, usd)).thenReturn(Optional.of(usdRate));

        BigDecimal result = service.convert("USD", "EUR", new BigDecimal("11"), date);
        assertEquals(0, result.compareTo(new BigDecimal("10")));
    }

    @Test
    void convert_shouldThrow_whenAmountNegative() {
        assertThrows(RuntimeException.class,
                () -> service.convert("USD", "EUR", new BigDecimal("-5"), date));
    }
}
