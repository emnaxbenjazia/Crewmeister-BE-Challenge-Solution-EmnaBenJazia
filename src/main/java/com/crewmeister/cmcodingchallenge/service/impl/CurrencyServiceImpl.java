package com.crewmeister.cmcodingchallenge.service.impl;

import com.crewmeister.cmcodingchallenge.dto.CurrencyDto;
import com.crewmeister.cmcodingchallenge.exception.NotFoundException;
import com.crewmeister.cmcodingchallenge.mapper.CurrencyMapper;
import com.crewmeister.cmcodingchallenge.model.Currency;
import com.crewmeister.cmcodingchallenge.provider.model.ParsedCurrencyData;
import com.crewmeister.cmcodingchallenge.repository.CurrencyRepository;
import com.crewmeister.cmcodingchallenge.service.CurrencyService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CurrencyServiceImpl implements CurrencyService {

    private final CurrencyRepository currencyRepository;
    private final MessageSource messageSource;
    private static final Logger log = LoggerFactory.getLogger(CurrencyServiceImpl.class);

    @Override
    public void ingestCurrencies(List<ParsedCurrencyData> parsedList) {
        int newCount = 0;
        for (ParsedCurrencyData parsed : parsedList) {
            if (!currencyRepository.existsById(parsed.getCode())) {
                Currency currency = Currency.builder()
                        .code(parsed.getCode())
                        .description(parsed.getDescription())
                        .build();
                currencyRepository.save(currency);
                newCount++;
            }
        }
        log.info("Currency ingestion completed. {} new currencies added.", newCount);
    }

    @Override
    public List<CurrencyDto> listCurrencies() {
        List<Currency> currencies = currencyRepository.findAll();
        if (currencies.isEmpty()) {
            throw new NotFoundException(messageSource.getMessage("error.data.missing", null, Locale.ENGLISH));
        }
        return CurrencyMapper.toDtoList(currencies);
    }
}
