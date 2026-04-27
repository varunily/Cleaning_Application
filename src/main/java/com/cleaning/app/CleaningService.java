package com.cleaning.app;

import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CleaningService {
    private static final List<String> TASKS = List.of(
            "Clean kitchen counters, sink, stove, and trash",
            "Sweep and mop kitchen plus dining area",
            "Clean bathrooms, mirrors, and restock essentials",
            "Vacuum living room and common hallway",
            "Dust shared surfaces and organize entry area",
            "Take out trash, recycling, and wipe bins",
            "Clean fridge shelves and check expired food"
    );

    private final AppProperties appProperties;
    private final NotificationService notificationService;
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final List<Housemate> housemates = new ArrayList<>(List.of(
            new Housemate(1, "AVINASH", "+15550001001", "#2563eb"),
            new Housemate(2, "SUJITH", "+15550001002", "#16a34a"),
            new Housemate(3, "SRIRAM", "+15550001003", "#dc2626"),
            new Housemate(4, "MADHAV", "+15550001004", "#9333ea"),
            new Housemate(5, "NEETHU", "+15550001005", "#f59e0b"),
            new Housemate(6, "BOO", "+15550001006", "#0891b2"),
            new Housemate(7, "VARUN", "+15550001007", "#be123c")
    ));
    private final List<CleaningTask> tasks = new ArrayList<>();

    public CleaningService(AppProperties appProperties, NotificationService notificationService) {
        this.appProperties = appProperties;
        this.notificationService = notificationService;
        ensureWeek(LocalDate.now());
    }

    public List<Housemate> housemates() {
        return housemates;
    }

    public List<CleaningTask> currentWeekTasks() {
        ensureWeek(LocalDate.now());
        LocalDate weekStart = weekStart(LocalDate.now());
        return tasks.stream()
                .filter(task -> task.getWeekStart().equals(weekStart))
                .sorted(Comparator.comparing(CleaningTask::getDueDate).thenComparing(task -> task.getAssignee().name()))
                .toList();
    }

    public Optional<CleaningTask> findTask(long taskId) {
        return tasks.stream().filter(task -> task.getId() == taskId).findFirst();
    }

    public void updateHousemate(long housemateId, String name, String phone) {
        housemates.stream()
                .filter(housemate -> housemate.id() == housemateId)
                .findFirst()
                .orElseThrow()
                .update(name, phone);
    }

    public void finishTask(long taskId, String performedWork, String photoPath) {
        CleaningTask task = findTask(taskId).orElseThrow();
        task.finish(performedWork, photoPath);
        String message = "%s finished: %s. Work done: %s. Dashboard: %s"
                .formatted(task.getAssignee().name(), task.getTitle(), performedWork, appProperties.publicUrl());
        notificationService.notifyAll(housemates, message);
    }

    public void assignThisWeekAndNotify() {
        ensureWeek(LocalDate.now());
        currentWeekTasks().forEach(task -> {
            String message = "Hi %s, this week your cleaning task is: %s. Open %s and hit Finish once done."
                    .formatted(task.getAssignee().name(), task.getTitle(), appProperties.publicUrl());
            notificationService.send(task.getAssignee(), message);
        });
    }

    public int completionPercent() {
        List<CleaningTask> weekTasks = currentWeekTasks();
        long finished = weekTasks.stream().filter(CleaningTask::isFinished).count();
        return weekTasks.isEmpty() ? 0 : Math.round((finished * 100f) / weekTasks.size());
    }

    private void ensureWeek(LocalDate date) {
        LocalDate weekStart = weekStart(date);
        boolean exists = tasks.stream().anyMatch(task -> task.getWeekStart().equals(weekStart));
        if (exists) {
            return;
        }

        int rotation = (int) (weekStart.toEpochDay() / 7 % housemates.size());
        for (int i = 0; i < housemates.size(); i++) {
            Housemate housemate = housemates.get((i + rotation) % housemates.size());
            LocalDate dueDate = weekStart.plusDays(i);
            tasks.add(new CleaningTask(
                    idGenerator.getAndIncrement(),
                    housemate,
                    "House",
                    TASKS.get(i),
                    weekStart,
                    dueDate
            ));
        }
    }

    private LocalDate weekStart(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
}
