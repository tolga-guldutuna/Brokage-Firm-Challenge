package com.brokenFirmChallenge.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Binds the static customer account to one customer record. Without a binding, access is denied. */
@Component
public class CustomerOwnership {

    private final String customerUid;

    public CustomerOwnership(@Value("${BROKERAGE_CUSTOMER_UID:}") String customerUid) {
        this.customerUid = customerUid;
    }

    public boolean owns(String requestedUid) {
        return !customerUid.isBlank() && customerUid.equals(requestedUid);
    }
}
