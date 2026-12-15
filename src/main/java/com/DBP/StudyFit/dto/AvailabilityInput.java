package com.DBP.StudyFit.dto;

public class AvailabilityInput {
    private String dayOfWeek;   // MONDAY ~ SUNDAY
    private String startTime;   // HH:mm
    private String endTime;     // HH:mm

    public AvailabilityInput(String dayOfWeek, String startTime, String endTime) {
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public boolean isBlank() {
        return isEmpty(dayOfWeek) && isEmpty(startTime) && isEmpty(endTime);
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }
}
