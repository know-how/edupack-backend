package com.edupack.notifications.sms.domain.context;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import static java.util.Objects.isNull;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Slf4j
public class SmsTransactionReferenceNumberGenerator {

    private static final String PATTERN = "yyyyMMddHHmmssSSS";

    public static String generate() {

        val nanoTime = String.valueOf(System.nanoTime());

        val suffix = nanoTime.substring(nanoTime.length() - 5);

        val prefix = DateTimeFormatter.ofPattern(PATTERN).format(LocalDateTime.now());

        val referenceNumber = prefix.concat("-").concat(suffix);

        log.debug("### Transaction reference number : {}", referenceNumber);

        return referenceNumber;
    }
}
