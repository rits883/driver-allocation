package com.loginext.challenge.driverAllocation.kafka.monitoring;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class FailedEventRegistryReader {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private static final String BASE_QUERY = """
            SELECT
                f.failed_event_id,
                f.event_id,
                f.order_reference,
                f.consumer_name,
                f.dlt_topic,
                f.dlt_partition,
                f.dlt_offset,
                f.exception_class,
                f.exception_message,
                f.payload_valid,
                f.detected_at,
                r.recovery_id,
                COALESCE(
                    r.status,
                    'NOT_REQUESTED'
                ) AS recovery_status,
                r.failure_stage
            """;

    private static final String FROM_QUERY = """
            FROM allocation_failed_event_registry f
            LEFT JOIN allocation_dlt_recovery r
                ON r.dlt_topic = f.dlt_topic
                AND r.dlt_partition = f.dlt_partition
                AND r.dlt_offset = f.dlt_offset
            """;

    private static final RowMapper<FailedEventResponse> ROW_MAPPER = (rs, rowNum) -> new FailedEventResponse(

            rs.getObject("failed_event_id", UUID.class),

            rs.getObject("event_id", UUID.class),

            rs.getString("order_reference"),

            rs.getString("consumer_name"),

            rs.getString("dlt_topic"),

            rs.getInt("dlt_partition"),

            rs.getLong("dlt_offset"),

            rs.getString("exception_class"),

            rs.getString("exception_message"),

            rs.getBoolean("payload_valid"),

            rs.getObject("detected_at", OffsetDateTime.class).toInstant(),

            rs.getObject("recovery_id", UUID.class),

            rs.getString("recovery_status"),

            rs.getString("failure_stage"));


    public Optional<FailedEventResponse> findById(UUID failedEventId) {

        String sql = BASE_QUERY + FROM_QUERY + """
                WHERE f.failed_event_id = :failedEventId
                """;

        var results = jdbcTemplate.query(sql, Map.of("failedEventId", failedEventId), ROW_MAPPER);

        return results.stream().findFirst();
    }


    public FailedEventPage search(String orderReference, String recoveryStatus, int page, int size) {

        StringBuilder filters = new StringBuilder(" WHERE 1 = 1 ");

        var params = new MapSqlParameterSource();

        if (orderReference != null && !orderReference.isBlank()) {

            filters.append("""
                    AND f.order_reference = :orderReference
                    """);

            params.addValue("orderReference", orderReference);
        }

        if (recoveryStatus != null && !recoveryStatus.isBlank()) {

            filters.append("""
                    AND COALESCE(
                        r.status,
                        'NOT_REQUESTED'
                    ) = :recoveryStatus
                    """);

            params.addValue("recoveryStatus", recoveryStatus);
        }

        String countSql = "SELECT COUNT(*) " + FROM_QUERY + filters;

        Long count = jdbcTemplate.queryForObject(countSql, params, Long.class);

        long total = count == null ? 0 : count;

        long offset = (long) page * size;

        params.addValue("limit", size);
        params.addValue("offset", offset);

        String searchSql = BASE_QUERY + FROM_QUERY + filters + """
                ORDER BY f.detected_at DESC,
                         f.failed_event_id
                LIMIT :limit
                OFFSET :offset
                """;

        var content = jdbcTemplate.query(searchSql, params, ROW_MAPPER);

        return new FailedEventPage(content, page, size, total, offset + content.size() < total);
    }
}