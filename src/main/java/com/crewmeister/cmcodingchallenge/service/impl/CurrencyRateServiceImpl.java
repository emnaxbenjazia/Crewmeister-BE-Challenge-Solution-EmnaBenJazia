package com.crewmeister.cmcodingchallenge.service.impl;

import com.crewmeister.cmcodingchallenge.dto.CurrencyRateDto;
import com.crewmeister.cmcodingchallenge.exception.BadRequestException;
import com.crewmeister.cmcodingchallenge.exception.NotFoundException;
import com.crewmeister.cmcodingchallenge.mapper.CurrencyRateMapper;
import com.crewmeister.cmcodingchallenge.model.Currency;
import com.crewmeister.cmcodingchallenge.model.CurrencyRate;
import com.crewmeister.cmcodingchallenge.provider.api.BundesbankApiClient;
import com.crewmeister.cmcodingchallenge.provider.model.ParsedRateData;
import com.crewmeister.cmcodingchallenge.repository.CurrencyRateRepository;
import com.crewmeister.cmcodingchallenge.repository.CurrencyRepository;
import com.crewmeister.cmcodingchallenge.service.CurrencyRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyRateServiceImpl implements CurrencyRateService {

    private final CurrencyRateRepository rateRepository;
    private final CurrencyRepository currencyRepository;
    private final MessageSource messageSource;
    private final BundesbankApiClient bundesbankApiClient;

    private static final MathContext MC = new MathContext(18);

    @Override
    public void ingestRates(List<ParsedRateData> parsedRates) {
        int newCount = 0;
        for (ParsedRateData parsed : parsedRates) {
            Currency currency = currencyRepository.findById(parsed.getCurrencyCode()).orElse(null);
            if (currency == null) continue;

            boolean exists = rateRepository.existsByDateAndCurrency_Code(parsed.getDate(), parsed.getCurrencyCode());
            if (!exists) {
                CurrencyRate rate = CurrencyRate.builder()
                        .currency(currency)
                        .date(parsed.getDate())
                        .convRate(parsed.getRate())
                        .build();
                rateRepository.save(rate);
                newCount++;
            }
        }
        log.info("Rate ingestion completed. {} new records added.", newCount);
    }
    
    @Override
    public void updateMissingRates() {
        LocalDate today = LocalDate.now();
        int totalAdded = 0;

        for (Currency c : currencyRepository.findAll()) {
            String code = c.getCode();
            if ("EUR".equalsIgnoreCase(code)) continue;

            LocalDate latest = rateRepository.findLatestDateByCurrency(code)
                .orElse(LocalDate.of(1999, 1, 1));

            LocalDate start = latest.plusDays(1);
            if (!start.isAfter(today)) {
                int added = bundesbankApiClient.fetchAndSaveNewRatesForCurrency(code, start, today);
                totalAdded += added;
            }
        }
        
        log.info("Bundesbank update complete: {} new rates added in total.", totalAdded);

    }



    @Override
    public List<CurrencyRateDto> getRatesByDate(LocalDate date) {
        LocalDate effectiveDate = (date != null) ? date : getLatestDate();
        List<CurrencyRate> rates = rateRepository.findAllByDate(effectiveDate);
        if (rates.isEmpty()) {
            throw new NotFoundException(messageSource.getMessage("error.rates.empty", null, Locale.ENGLISH));
        }
        return CurrencyRateMapper.toDtoList(rates);
    }

    @Override
    public Page<CurrencyRateDto> getAllRates(Pageable pageable) {
        Page<CurrencyRate> page = rateRepository.findAll(pageable);
        if (page.isEmpty()) {
            throw new NotFoundException(
                messageSource.getMessage("error.data.missing", null, Locale.ENGLISH)
            );
        }
        return page.map(CurrencyRateMapper::toDto);
    }


    @Override
    public CurrencyRateDto getRateByDate(String currencyCode, LocalDate date) {
        validateCode(currencyCode);
        String code = currencyCode.toUpperCase();
        LocalDate effectiveDate = (date != null) ? date : getLatestDate();

        if ("EUR".equals(code)) {
            Currency eur = new Currency("EUR", "Euro");
            return CurrencyRateMapper.toDto(
                    new CurrencyRate(null, effectiveDate, eur, BigDecimal.ONE)
            );
        }

        Currency currency = currencyRepository.findById(code)
                .orElseThrow(() -> new NotFoundException(
                        messageSource.getMessage("error.currency.notfound", new Object[]{code}, Locale.ENGLISH)
                ));

        CurrencyRate rate = rateRepository.findByDateAndCurrency(effectiveDate, currency)
                .orElseThrow(() -> new NotFoundException(
                        messageSource.getMessage("error.rate.notfound",
                                new Object[]{code, effectiveDate}, Locale.ENGLISH)
                ));

        return CurrencyRateMapper.toDto(rate);
    }

    @Override
    public BigDecimal convert(String fromCurrency, String toCurrency, BigDecimal amount, LocalDate date) {
        if (amount == null || amount.signum() < 0)
            throw new BadRequestException(messageSource.getMessage("error.amount.invalid", null, Locale.ENGLISH));

        String from = fromCurrency.toUpperCase();
        String to = toCurrency.toUpperCase();
        LocalDate effectiveDate = (date != null) ? date : getLatestDate();

        if (from.equals(to)) return amount;

        BigDecimal fromRate = getRateByDate(from, effectiveDate).getConvRate();
        BigDecimal amountInEur = from.equals("EUR")
                ? amount
                : amount.divide(fromRate, MC);

        BigDecimal toRate = getRateByDate(to, effectiveDate).getConvRate();
        BigDecimal result = to.equals("EUR")
                ? amountInEur
                : amountInEur.multiply(toRate, MC);

        return result;
    }


    private LocalDate getLatestDate() {
        return rateRepository.findLatestDate()
                .orElseThrow(() -> new NotFoundException(
                        messageSource.getMessage("error.data.missing", null, Locale.ENGLISH)
                ));
    }

    private void validateCode(String code) {
        if (code == null || code.isBlank())
            throw new BadRequestException(messageSource.getMessage("error.currency.empty", null, Locale.ENGLISH));
        if (!code.matches("^[A-Za-z]{3}$"))
            throw new BadRequestException(messageSource.getMessage("error.currency.invalid", null, Locale.ENGLISH));
    }
}
