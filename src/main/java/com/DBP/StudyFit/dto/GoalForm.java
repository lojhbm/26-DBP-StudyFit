package com.DBP.StudyFit.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class GoalForm {
    private String title;
    private String description;

    // <input type="date"> 는 yyyy-MM-dd 로 보내므로 형식을 지정한다.
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dueDate;

    public GoalForm() {
    }

    public GoalForm(String title, String description, LocalDate dueDate) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}