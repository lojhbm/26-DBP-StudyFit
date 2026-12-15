package com.DBP.StudyFit.dto;

import java.util.ArrayList;
import java.util.List;

public class AvailabilityForm {
    private Integer teamId;
    private List<AvailabilityInput> slots = new ArrayList<>();

    public AvailabilityForm(Integer teamId, List<AvailabilityInput> slots) {
        this.teamId = teamId;
        this.slots = slots;
    }

    public Integer getTeamId() {
        return teamId;
    }

    public void setTeamId(Integer teamId) {
        this.teamId = teamId;
    }

    public List<AvailabilityInput> getSlots() {
        return slots;
    }

    public void setSlots(List<AvailabilityInput> slots) {
        this.slots = slots;
    }
}
