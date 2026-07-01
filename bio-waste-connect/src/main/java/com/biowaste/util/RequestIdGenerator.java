package com.biowaste.util;

import com.biowaste.repository.PickupRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class RequestIdGenerator {

    @Autowired
    @Lazy
    private PickupRequestRepository repository;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    public String generate() {
        String datePart = LocalDate.now().format(DATE_FMT);
        String prefix = "BWC-" + datePart + "-";
        long count = repository.countByRequestIdStartingWith(prefix);
        String candidate = prefix + String.format("%04d", count + 1);
        int offset = 1;
        while (repository.existsByRequestId(candidate)) {
            offset++;
            candidate = prefix + String.format("%04d", count + offset);
        }
        return candidate;
    }
}
