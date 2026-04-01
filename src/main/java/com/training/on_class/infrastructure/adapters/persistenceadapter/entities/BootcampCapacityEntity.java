package com.training.on_class.infrastructure.adapters.persistenceadapter.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("bootcamp_capacity")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BootcampCapacityEntity {
    @Id
    private Long id;
    private Long bootcampId;
    private Long capacityId;
}
