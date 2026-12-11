package com.hotelhub.repository;

import com.hotelhub.model.housekeeping.HousekeepingTask;
import java.util.List;
import java.util.Optional;

public interface HousekeepingTaskRepository {
    int nextId();

    void save(HousekeepingTask task);

    void removePendingByBookingId(int sourceBookingId);

    Optional<HousekeepingTask> findById(int taskId);

    List<HousekeepingTask> findPendingTasks();

    List<HousekeepingTask> findAll();
}
