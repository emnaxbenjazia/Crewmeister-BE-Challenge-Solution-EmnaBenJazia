package com.crewmeister.cmcodingchallenge.service;

import com.crewmeister.cmcodingchallenge.dto.CurrencyDto;
import com.crewmeister.cmcodingchallenge.exception.NotFoundException;
import com.crewmeister.cmcodingchallenge.model.Currency;
import com.crewmeister.cmcodingchallenge.provider.model.ParsedCurrencyData;
import com.crewmeister.cmcodingchallenge.repository.CurrencyRepository;
import com.crewmeister.cmcodingchallenge.service.impl.CurrencyServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;

import java.util.*;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CurrencyServiceImplTest {

    @Mock
    private CurrencyRepository currencyRepository;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private CurrencyServiceImpl service;

    private ParsedCurrencyData parsedUsd;

    @BeforeEach
    void setUp() {
        parsedUsd = new ParsedCurrencyData("USD", "US Dollar");
    }


    @Test
    void ingestCurrencies_shouldSaveNewCurrency() {
        when(currencyRepository.existsById("USD")).thenReturn(false);

        service.ingestCurrencies(List.of(parsedUsd));

        verify(currencyRepository, times(1)).save(any(Currency.class));
    }

    @Test
    void ingestCurrencies_shouldSkipExistingCurrency() {
        when(currencyRepository.existsById("USD")).thenReturn(true);

        service.ingestCurrencies(List.of(parsedUsd));

        verify(currencyRepository, never()).save(any(Currency.class));
    }


    @Test
    void listCurrencies_shouldReturnDtos_whenDataExists() {
        List<Currency> currencies = List.of(
                new Currency("USD", "US Dollar"),
                new Currency("EUR", "Euro")
        );

        when(currencyRepository.findAll()).thenReturn(currencies);

        List<CurrencyDto> result = service.listCurrencies();

        assertEquals(2, result.size());
        assertEquals("USD", result.get(0).getCode());
        assertEquals("US Dollar", result.get(0).getDescription());
    }

    @Test
    void listCurrencies_shouldThrowNotFound_whenEmpty() {
        when(currencyRepository.findAll()).thenReturn(Collections.emptyList());
        when(messageSource.getMessage("error.data.missing", null, Locale.ENGLISH))
                .thenReturn("No currencies found");

        assertThrows(NotFoundException.class, service::listCurrencies);
    }
}
