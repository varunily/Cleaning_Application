package com.cleaning.app;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class CleaningTask {
    private final long id;
    private final Housemate assignee;
    private final String room;
    private final String title;
    private final LocalDate weekStart;
    private final LocalDate dueDate;
    private boolean finished;
    private String performedWork;
    private String photoPath;
    private LocalDateTime completedAt;

    public CleaningTask(long id, Housemate assignee, String room, String title, LocalDate weekStart, LocalDate dueDate) {
        this.id = id;
        this.assignee = assignee;
        this.room = room;
        this.title = title;
        this.weekStart = weekStart;
        this.dueDate = dueDate;
    }

    public long getId() {
        return id;
    }

    public Housemate getAssignee() {
        return assignee;
    }

    public String getRoom() {
        return room;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getWeekStart() {
        return weekStart;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isFinished() {
        return finished;
    }

    public String getPerformedWork() {
        return performedWork;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void finish(String performedWork, String photoPath) {
        this.finished = true;
        this.performedWork = performedWork;
        if (photoPath != null && !photoPath.isBlank()) {
            this.photoPath = photoPath;
        }
        this.completedAt = LocalDateTime.now();
    }
}
