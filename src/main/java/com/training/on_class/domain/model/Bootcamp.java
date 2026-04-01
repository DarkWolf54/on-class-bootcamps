package com.training.on_class.domain.model;

import com.training.on_class.domain.exceptions.BusinessException;

import java.time.LocalDate;
import java.util.List;

public class Bootcamp {

    public static final int BOOTCAMP_MAX_CAPACITY = 4;
    private final Long id;
    private final String name;
    private final String description;
    private final LocalDate launchDate;
    private final Integer duration;
    private final List<Long> capacityIds;

    public Bootcamp(Long id, String name, String description, LocalDate launchDate, Integer duration, List<Long> capacityIds) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.launchDate = launchDate;
        this.duration = duration;

        if (capacityIds == null || capacityIds.isEmpty()) {
            throw new BusinessException("El bootcamp debe tener al menos una capacidad asociada.");
        }

        if (capacityIds.size() > BOOTCAMP_MAX_CAPACITY) {
            throw new BusinessException("Un bootcamp no puede tener más de 4 capacidades.");
        }

        long uniqueCount = capacityIds.stream().distinct().count();
        if (uniqueCount != capacityIds.size()) {
            throw new BusinessException("El bootcamp no puede tener capacidades duplicadas.");
        }

        this.capacityIds = capacityIds;
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalDate getLaunchDate() { return launchDate; }
    public Integer getDuration() { return duration; }
    public List<Long> getCapacityIds() { return capacityIds; }
}