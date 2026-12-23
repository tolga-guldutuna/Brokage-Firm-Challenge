package com.brokenFirmChallenge.util.mapper;

import com.brokenFirmChallenge.model.dto.OrderDTO;
import com.brokenFirmChallenge.model.enums.OrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OrderMapperTest {
    @Test
    void assignsNewIdsAndPreservesBusinessFields() {
        var request = new OrderDTO();
        request.setUid("incoming-id");
        request.setCustomerUid("customer-1");
        request.setAssetName("DEMO");
        request.setPrice(new BigDecimal("19.95"));
        request.setSize(new BigDecimal("2"));
        request.setStatus(OrderStatus.PENDING);
        request.setCreateDate(LocalDateTime.of(2025, 1, 1, 10, 0));

        var first = OrderMapper.toDTO(OrderMapper.toEntity(request));
        var second = OrderMapper.toDTO(OrderMapper.toEntity(request));

        assertThat(UUID.fromString(first.getUid())).isNotNull();
        assertThat(first.getUid()).isNotEqualTo(second.getUid()).isNotEqualTo(request.getUid());
        assertThat(first).usingRecursiveComparison().ignoringFields("uid").isEqualTo(request);
    }
}
