package com.training.on_class.infrastructure.adapters.persistenceadapter.repositories;

import com.training.on_class.infrastructure.adapters.persistenceadapter.entities.BootcampProjection;
import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
public class IBootcampCustomRepositoryImpl implements IBootcampCustomRepository {

    private final DatabaseClient databaseClient;

    @Override
    public Mono<List<BootcampProjection>> findBootcampsPaginatedCustom(
      int limit, int offset, String dbSortColumn, String dbSortDirection) {

        String query = buildSafeQuery(dbSortColumn, dbSortDirection);

        return databaseClient.sql(query)
          .bind("limit", limit)
          .bind("offset", offset)
          .map(row -> {
              Long id = row.get("id", Long.class);
              String name = row.get("name", String.class);
              String description = row.get("description", String.class);
              LocalDate launchDate = row.get("launch_date", LocalDate.class);
              Integer duration = row.get("duration", Integer.class);
              Long capacityCount = row.get("capacity_count", Long.class);
              Long[] capacityIdsArray = row.get("capacity_ids", Long[].class);

              List<Long> capacityIds = capacityIdsArray != null ? Arrays.asList(capacityIdsArray) : List.of();

              capacityIds = capacityIds.stream().filter(Objects::nonNull).toList();

              return new BootcampProjection(
                id, name, description, launchDate, duration,
                capacityCount != null ? capacityCount.intValue() : 0,
                capacityIds
              );
          })
          .all()
          .collectList();
    }

    private String buildSafeQuery(String sortColumn, String sortDirection) {
        String baseQuery = "SELECT b.id, b.name, b.description, b.launch_date, b.duration, " +
          "COUNT(bc.capacity_id) as capacity_count, " +
          "ARRAY_AGG(bc.capacity_id) as capacity_ids " +
          "FROM bootcamp b " +
          "LEFT JOIN bootcamp_capacity bc ON b.id = bc.bootcamp_id " +
          "GROUP BY b.id, b.name, b.description, b.launch_date, b.duration ";

        boolean isCapacityCount = "capacity_count".equals(sortColumn);
        boolean isDesc = "DESC".equals(sortDirection);

        if (isCapacityCount) {
            return isDesc
              ? baseQuery + "ORDER BY capacity_count DESC LIMIT :limit OFFSET :offset"
              : baseQuery + "ORDER BY capacity_count ASC LIMIT :limit OFFSET :offset";
        } else {
            return isDesc
              ? baseQuery + "ORDER BY b.name DESC LIMIT :limit OFFSET :offset"
              : baseQuery + "ORDER BY b.name ASC LIMIT :limit OFFSET :offset";
        }
    }
}
