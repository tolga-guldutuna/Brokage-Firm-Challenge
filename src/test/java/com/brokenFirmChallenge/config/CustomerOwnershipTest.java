package com.brokenFirmChallenge.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerOwnershipTest {

    @Test
    void deniesEverythingWhenNoCustomerIsBound() {
        CustomerOwnership unbound = new CustomerOwnership("");
        assertThat(unbound.owns("")).isFalse();
        assertThat(unbound.owns(null)).isFalse();
        assertThat(unbound.owns("customer-a")).isFalse();
    }

    @Test
    void allowsOnlyTheBoundCustomer() {
        CustomerOwnership bound = new CustomerOwnership("customer-a");
        assertThat(bound.owns("customer-a")).isTrue();
        assertThat(bound.owns("customer-b")).isFalse();
        assertThat(bound.owns(null)).isFalse();
    }
}
