package com.DBP.StudyFit.manager;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.DBP.StudyFit.dao.AvailabilityDAO;
import com.DBP.StudyFit.dao.TeamMemberDAO;
import com.DBP.StudyFit.domain.Availability;
import com.DBP.StudyFit.domain.CommonAvailabilityStatus;
import com.DBP.StudyFit.domain.CommonTimeSlot;
import com.DBP.StudyFit.dto.AvailabilityForm;
import com.DBP.StudyFit.dto.AvailabilityInput;
import com.DBP.StudyFit.dto.CommonAvailabilityResult;

@Service
public class AvailabilityManager {
    static final int MAX_SLOTS = 50;

    private static final DateTimeFormatter INPUT_TIME =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter OUTPUT_TIME = DateTimeFormatter.ofPattern("HH:mm");

    static final String MSG_NO_COMMON_TIME = "공통 가능 시간이 없습니다.";

    private final AvailabilityDAO availabilityDAO;
    private final TeamMemberDAO teamMemberDAO;

    public AvailabilityManager(AvailabilityDAO availabilityDAO, TeamMemberDAO teamMemberDAO) {
        this.availabilityDAO = availabilityDAO;
        this.teamMemberDAO = teamMemberDAO;
    }

    public AvailabilityForm getAvailability(Integer teamId, Integer userId) {
        List<Availability> saved = availabilityDAO.findByTeamAndUser(teamId, userId);
        if (saved == null) {
            throw new IllegalStateException("활동 가능 시간 조회에 실패했습니다.");
        }

        List<Availability> sorted = new ArrayList<>(saved);
        sorted.sort(Comparator.comparing(Availability::getDayOfWeek)
                .thenComparing(Availability::getStartTime));

        List<AvailabilityInput> slots = new ArrayList<>();
        for (Availability a : sorted) {
            slots.add(new AvailabilityInput(
                    a.getDayOfWeek().name(),
                    a.getStartTime().format(OUTPUT_TIME),
                    a.getEndTime().format(OUTPUT_TIME)));
        }
        return new AvailabilityForm(teamId, slots);
    }

    public Map<String, String> saveAvailability(Integer teamId, Integer userId, List<AvailabilityInput> inputs) {
        Map<String, String> errors = new LinkedHashMap<>();
        List<Availability> slots = validateAndConvert(inputs, errors);
        if (!errors.isEmpty()) {
            return errors;
        }

        if (!availabilityDAO.replaceByTeamAndUser(teamId, userId, slots)) {
            throw new IllegalStateException("활동 가능 시간 저장에 실패했습니다.");
        }
        return errors;
    }

    public CommonAvailabilityResult calculateCommonAvailability(Integer teamId) {
        List<Long> memberIds = teamMemberDAO.findMemberIdsByTeamId(teamId);
        if (memberIds == null) {
            throw new IllegalStateException("팀원 조회에 실패했습니다.");
        }
        List<Availability> saved = availabilityDAO.findByTeam(teamId);
        if (saved == null) {
            throw new IllegalStateException("활동 가능 시간 조회에 실패했습니다.");
        }

        // 팀원별 가능 시간 (등록하지 않은 팀원은 키가 없다)
        Map<Long, List<CommonTimeSlot>> slotsByMember = new LinkedHashMap<>();
        for (Availability a : saved) {
            long memberId = a.getTeamMember().getMemberId().longValue();
            slotsByMember
                    .computeIfAbsent(memberId, k -> new ArrayList<>())
                    .add(CommonTimeSlot.from(a));
        }

        List<Long> missing = new ArrayList<>();
        for (Long memberId : memberIds) {
            if (!slotsByMember.containsKey(memberId)) {
                missing.add(memberId);
            }
        }
        if (!missing.isEmpty()) {
            return new CommonAvailabilityResult(teamId, new ArrayList<>(), missing,
                    CommonAvailabilityStatus.INCOMPLETE,
                    "가능 시간을 등록하지 않은 팀원이 있어 공통 가능 시간을 확정할 수 없습니다. (미등록 "
                            + missing.size() + "명)");
        }

        // 팀원 한 명씩 교집합을 좁혀 간다. 도중에 비면 더 계산할 필요가 없음
        List<CommonTimeSlot> common = null;
        for (Long memberId : memberIds) {
            List<CommonTimeSlot> mine = mergeAdjacent(slotsByMember.get(memberId));
            common = (common == null) ? mine : intersect(common, mine);
            if (common.isEmpty()) {
                break;
            }
        }

        if (common == null || common.isEmpty()) {   // common == null: 팀원이 한 명도 없는 경우
            return new CommonAvailabilityResult(teamId, new ArrayList<>(), new ArrayList<>(),
                    CommonAvailabilityStatus.NO_COMMON_TIME, MSG_NO_COMMON_TIME);
        }
        return new CommonAvailabilityResult(teamId, common, new ArrayList<>(),
                CommonAvailabilityStatus.AVAILABLE, null);
    }

    // 두 목록의 모든 구간 쌍에서 교집합을 모아 (요일, 시작 순)으로 정리
    private static List<CommonTimeSlot> intersect(List<CommonTimeSlot> a, List<CommonTimeSlot> b) {
        List<CommonTimeSlot> result = new ArrayList<>();
        for (CommonTimeSlot x : a) {
            for (CommonTimeSlot y : b) {
                CommonTimeSlot overlap = x.intersect(y);
                if (overlap != null) {
                    result.add(overlap);
                }
            }
        }
        return mergeAdjacent(result);
    }

    // (요일, 시작 순)으로 정렬하고, 같은 요일에서 겹치거나 맞닿은 구간은 하나로 합친다.
    private static List<CommonTimeSlot> mergeAdjacent(List<CommonTimeSlot> slots) {
        List<CommonTimeSlot> sorted = new ArrayList<>(slots);
        sorted.sort(Comparator.comparing(CommonTimeSlot::getDayOfWeek)
                .thenComparing(CommonTimeSlot::getStartTime));

        List<CommonTimeSlot> merged = new ArrayList<>();
        for (CommonTimeSlot slot : sorted) {
            int last = merged.size() - 1;
            if (last >= 0 && merged.get(last).canMergeWith(slot)) {
                merged.set(last, merged.get(last).mergeWith(slot));
            } else {
                merged.add(slot);
            }
        }
        return merged;
    }

    private List<Availability> validateAndConvert(List<AvailabilityInput> inputs, Map<String, String> errors) {
        List<ParsedSlot> parsed = new ArrayList<>();
        int filled = 0;

        if (inputs != null) {
            for (int i = 0; i < inputs.size(); i++) {
                AvailabilityInput input = inputs.get(i);
                if (input == null || input.isBlank()) {
                    continue; // 빈 줄은 무시
                }
                filled++;

                DayOfWeek day = parseDay(input.getDayOfWeek(), i, errors);
                LocalTime start = parseTime(input.getStartTime(), "시작", "slots[" + i + "].startTime", errors);
                LocalTime end = parseTime(input.getEndTime(), "종료", "slots[" + i + "].endTime", errors);

                if (day != null && start != null && end != null) {
                    if (start.isBefore(end)) {
                        parsed.add(new ParsedSlot(i, day, start, end));
                    } else {
                        errors.put("slots[" + i + "].time", "시작 시간은 종료 시간보다 빨라야 합니다.");
                    }
                }
            }
        }

        if (filled > MAX_SLOTS) {
            errors.put("slots", "활동 가능 시간은 최대 " + MAX_SLOTS + "개까지 등록할 수 있습니다.");
        }

        sortSlots(parsed);
        checkOverlap(parsed, errors);

        List<Availability> result = new ArrayList<>();
        for (ParsedSlot p : parsed) {
            // id, teamMember 는 DAO 가 teamId/userId 로 처리하므로 null
            result.add(new Availability(null, null, p.day, p.start, p.end));
        }
        return result;
    }

    private static void sortSlots(List<ParsedSlot> parsed) {
        parsed.sort(Comparator.<ParsedSlot, DayOfWeek>comparing(p -> p.day)
                .thenComparing(p -> p.start)
                .thenComparingInt(p -> p.index));
    }

    private void checkOverlap(List<ParsedSlot> sorted, Map<String, String> errors) {
        DayOfWeek currentDay = null;
        LocalTime latestEnd = null;
        for (ParsedSlot p : sorted) {
            if (p.day != currentDay) {
                currentDay = p.day;
                latestEnd = p.end;
                continue;
            }
            if (p.start.isBefore(latestEnd) && !errors.containsKey("slots[" + p.index + "].time")) {
                errors.put("slots[" + p.index + "].time", "같은 요일의 다른 시간대와 겹칩니다.");
            }
            if (p.end.isAfter(latestEnd)) {
                latestEnd = p.end;
            }
        }
    }

    private DayOfWeek parseDay(String value, int index, Map<String, String> errors) {
        String key = "slots[" + index + "].dayOfWeek";
        if (value == null || value.trim().isEmpty()) {
            errors.put(key, "요일을 선택해 주세요.");
            return null;
        }
        try {
            return DayOfWeek.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            errors.put(key, "올바른 요일이 아닙니다.");
            return null;
        }
    }

    private LocalTime parseTime(String value, String label, String key, Map<String, String> errors) {
        if (value == null || value.trim().isEmpty()) {
            errors.put(key, label + " 시간을 입력해 주세요.");
            return null;
        }
        try {
            return LocalTime.parse(value.trim(), INPUT_TIME);
        } catch (DateTimeParseException e) {
            errors.put(key, label + " 시간은 HH:mm 형식(예: 09:30)이어야 합니다.");
            return null;
        }
    }

    // 검증을 통과한 한 줄 (원래 줄 번호 포함)
    private static final class ParsedSlot {
        final int index;
        final DayOfWeek day;
        final LocalTime start;
        final LocalTime end;

        ParsedSlot(int index, DayOfWeek day, LocalTime start, LocalTime end) {
            this.index = index;
            this.day = day;
            this.start = start;
            this.end = end;
        }
    }
}
