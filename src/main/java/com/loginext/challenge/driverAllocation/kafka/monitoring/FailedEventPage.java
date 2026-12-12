package com.loginext.challenge.driverAllocation.kafka.monitoring;

import java.util.List;

public record FailedEventPage(

        List<FailedEventResponse> content,

        int page,

        int size,

        long totalElements,

        boolean hasNext

) {
}