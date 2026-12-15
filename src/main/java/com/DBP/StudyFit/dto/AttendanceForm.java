package com.DBP.StudyFit.dto;

import java.util.ArrayList;
import java.util.List;

public class AttendanceForm {
    private Integer scheduleId;
    private List<AttendanceInput> attendanceEntries = new ArrayList<>();

    public AttendanceForm() {
    }

    public AttendanceForm(Integer scheduleId, List<AttendanceInput> attendanceEntries) {
        this.scheduleId = scheduleId;
        this.attendanceEntries = attendanceEntries;
    }

    public Integer getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(Integer scheduleId) {
        this.scheduleId = scheduleId;
    }

    public List<AttendanceInput> getAttendanceEntries() {
        return attendanceEntries;
    }

    public void setAttendanceEntries(List<AttendanceInput> attendanceEntries) {
        this.attendanceEntries = attendanceEntries;
    }
}