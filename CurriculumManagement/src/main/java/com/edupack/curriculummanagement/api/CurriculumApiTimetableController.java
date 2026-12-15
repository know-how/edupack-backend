package com.edupack.curriculummanagement.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.curriculummanagement.Models.CurriculumClass;
import com.edupack.curriculummanagement.Models.CurriculumTimetableEntry;
import com.edupack.curriculummanagement.Repositories.CurriculumClassRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumTimetableRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/curriculum/timetable")
@RequiredArgsConstructor
public class CurriculumApiTimetableController {

    private final CurriculumTimetableRepository timetableRepository;
    private final CurriculumClassRepository classRepository;

    @GetMapping("/all")
    public List<CurriculumTimetableEntry> all() {
        return timetableRepository.findAllByDeletedIsFalseOrderByDayOfWeekAscStartTimeAsc();
    }

    @GetMapping("/class/{classId}")
    public List<CurriculumTimetableEntry> byClass(@PathVariable long classId) {
        return timetableRepository.findAllByCurriculumClass_IdAndDeletedIsFalseOrderByDayOfWeekAscStartTimeAsc(classId);
    }

    @GetMapping("/{id}")
    public CurriculumTimetableEntry byId(@PathVariable long id) {
        return find(id);
    }

    @PostMapping
    public CurriculumTimetableEntry create(@RequestBody TimetableCommand command) {
        CurriculumTimetableEntry entry = new CurriculumTimetableEntry();
        apply(entry, command);
        return timetableRepository.save(entry);
    }

    @PutMapping("/{id}")
    public CurriculumTimetableEntry update(@PathVariable long id, @RequestBody TimetableCommand command) {
        CurriculumTimetableEntry entry = find(id);
        apply(entry, command);
        return timetableRepository.save(entry);
    }

    @DeleteMapping("/{id}")
    public void softDelete(@PathVariable long id) {
        CurriculumTimetableEntry entry = find(id);
        entry.setDeleted(true);
        timetableRepository.save(entry);
    }

    @DeleteMapping("/hard/{id}")
    public void hardDelete(@PathVariable long id) {
        timetableRepository.deleteById(id);
    }

    private CurriculumTimetableEntry find(long id) {
        return timetableRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Timetable entry " + id + " does not exist"));
    }

    private void apply(CurriculumTimetableEntry entry, TimetableCommand command) {
        if (command.getCurriculumClassId() == null) {
            throw new InvalidRequestException("Class should be provided");
        }
        CurriculumClass curriculumClass = classRepository.findById(command.getCurriculumClassId())
                .orElseThrow(() -> new InvalidRequestException("Class " + command.getCurriculumClassId() + " does not exist"));

        entry.setCurriculumClass(curriculumClass);
        entry.setDayOfWeek(command.getDayOfWeek());
        entry.setVenue(command.getVenue());
        entry.setStartTime(parseTime(command.getStartTime(), "Start time"));
        entry.setEndTime(parseTime(command.getEndTime(), "End time"));
    }

    private LocalTime parseTime(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException(label + " should be provided");
        }
        try {
            return LocalTime.parse(value);
        } catch (DateTimeParseException ex) {
            throw new InvalidRequestException(label + " is not a valid time");
        }
    }

    @Data
    public static class TimetableCommand {
        private Long curriculumClassId;
        private String dayOfWeek;
        private String startTime;
        private String endTime;
        private String venue;
    }
}
