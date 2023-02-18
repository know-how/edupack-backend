package com.edupack.commons.payments;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.commons.payments
 * @Date 7/11/2022
 */
public enum PaymentStatus {
    INITIATED(false, "Transaction has been initiated", 301),
    PROCESSING(false, "Transaction is being processed", 302),
    PENDING(false, "Transaction is Pending processing", 303),
    TERMINATED(true, "Transaction is terminated", 305),
    FAILED(true, "Transaction has failed", 300),
    TIME_OUT(true, "Transaction timed out", 306),
    CLOSED(true, "Transaction is closed", 307),
    SUCCESS(true, "Transaction was successfully completed", 304),
    INSUFFICIENT_FUNDS(true, "Transaction failed due to insufficient funds present", 308),
    CANCELLED(true, "Transaction was cancelled", 309),
    ERROR(true, "An error has occurred", 310);

    public final boolean terminal;
    public final String message;
    public final Integer code;

    PaymentStatus(Boolean isTerminal, String message, Integer code) {
        this.terminal = isTerminal;
        this.message = message;
        this.code = code;
    }
}
