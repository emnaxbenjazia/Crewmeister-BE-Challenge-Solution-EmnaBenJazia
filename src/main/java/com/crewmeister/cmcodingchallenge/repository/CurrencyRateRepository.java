package com.crewmeister.cmcodingchallenge.repository;

import com.crewmeister.cmcodingchallenge.model.Currency;
import com.crewmeister.cmcodingchallenge.model.CurrencyRate;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;

@Repository
public interface CurrencyRateRepository extends JpaRepository<CurrencyRate, Long> {

    Optional<CurrencyRate> findByDateAndCurrency(LocalDate date, Currency currency);

    @Query("select cr from CurrencyRate cr where cr.date = :date order by cr.currency.code")
    List<CurrencyRate> findAllByDate(LocalDate date);

    boolean existsByDateAndCurrency_Code(LocalDate date, String currencyCode);

    @Query("select max(cr.date) from CurrencyRate cr")
    Optional<LocalDate> findLatestDate();

    @Query("SELECT MAX(r.date) FROM CurrencyRate r WHERE r.currency.code = :code")
    Optional<LocalDate> findLatestDateByCurrency(@Param("code") String code);

}
