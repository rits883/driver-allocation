package com.loginext.challenge.driverAllocation.kafka.events;

import com.loginext.challenge.driverAllocation.exception.InvalidAllocationEventException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;

public class AllocationEventCodecTest {



    private AllocationEventCodec codec;

    @BeforeEach
    void setUp() {

        codec = new AllocationEventCodec(
                JsonMapper.builder().build()
        );
    }

    @Test
    void shouldEncodeAndDecodeEvent() {

        AllocationOutcomeEvent event =
                AllocationOutcomeEvent.create(
                        "ORD-1001",
                        100L,
                        20L,
                        4L,
                        120L
                );

        String payload = codec.encode(event);

        AllocationOutcomeEvent decoded =
                codec.decode("ORD-1001", payload);

        assertEquals(event, decoded);
        assertEquals(event.eventId(), decoded.eventId());
    }

    @Test
    void shouldRejectInvalidJson() {

        assertThrows(
                InvalidAllocationEventException.class,
                () -> codec.decode(
                        "ORD-1001",
                        "invalid-json"
                )
        );
    }

    @Test
    void shouldRejectMismatchedKafkaKey() {

        AllocationOutcomeEvent event =
                AllocationOutcomeEvent.create(
                        "ORD-1001",
                        100L,
                        20L,
                        4L,
                        120L
                );

        String payload = codec.encode(event);

        assertThrows(
                InvalidAllocationEventException.class,
                () -> codec.decode(
                        "ORD-2001",
                        payload
                )
        );
    }

    @Test
    void shouldEncodeAndDecodeRejectedEvent() {

        AllocationOutcomeEvent event =
                AllocationOutcomeEvent.create(
                        "ORD-1002",
                        100L,
                        20L,
                        null,
                        null
                );

        String payload = codec.encode(event);

        AllocationOutcomeEvent decoded =
                codec.decode("ORD-1002", payload);

        assertEquals(event, decoded);
        assertNull(decoded.driverId());
        assertNull(decoded.availableAt());
    }





}
