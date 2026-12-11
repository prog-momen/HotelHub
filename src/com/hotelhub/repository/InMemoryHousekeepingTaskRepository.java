package com.hotelhub.repository;

import com.hotelhub.model.housekeeping.HousekeepingTask;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class InMemoryHousekeepingTaskRepository implements HousekeepingTaskRepository {
    private final Map<Integer, HousekeepingTask> tasksById = new LinkedHashMap<>();
    private final AtomicInteger sequenceGenerator = new AtomicInteger(1);

    @Override
    public int nextId() {
        return sequenceGenerator.getAndIncrement();
    }

    @Override
    public void save(HousekeepingTask task) {
        tasksById.put(task.getTaskId(), task);
    }

    @Override
    public void removePendingByBookingId(int sourceBookingId) {
        Iterator<Map.Entry<Integer, HousekeepingTask>> entryIterator = tasksById.entrySet().iterator();
        while (entryIterator.hasNext()) {
            HousekeepingTask currentTask = entryIterator.next().getValue();
            if (currentTask.getSourceBookingId() == sourceBookingId && currentTask.isPending()) {
                entryIterator.remove();
            }
        }
    }

    @Override
    public Optional<HousekeepingTask> findById(int taskId) {
        return Optional.ofNullable(tasksById.get(taskId));
    }

    @Override
    public List<HousekeepingTask> findPendingTasks() {
        List<HousekeepingTask> pendingTasks = new ArrayList<>();
        for (HousekeepingTask currentTask : tasksById.values()) {
            if (currentTask.isPending()) {
                pendingTasks.add(currentTask);
            }
        }
        return Collections.unmodifiableList(pendingTasks);
    }

    @Override
    public List<HousekeepingTask> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(tasksById.values()));
    }
}
