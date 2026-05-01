package com.ksu.assistant.controller;

import com.ksu.assistant.dto.LessonDTO;
import com.ksu.assistant.model.Lesson;
import com.ksu.assistant.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/schedule")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class ScheduleController {
    
    private final LessonRepository lessonRepository;
    
    // Получить расписание на сегодня для группы
    @GetMapping("/today/{groupId}")
    public ResponseEntity<List<LessonDTO>> getTodaySchedule(@PathVariable Long groupId) {
        String dayOfWeek = java.time.LocalDate.now()
            .getDayOfWeek()
            .getDisplayName(TextStyle.FULL, new Locale("ru"));
        // Normalize to Title Case (e.g. "понедельник" -> "Понедельник") to match stored values
        dayOfWeek = dayOfWeek.substring(0,1).toUpperCase() + dayOfWeek.substring(1).toLowerCase();
        
        List<LessonDTO> lessons = lessonRepository
            .findByGroupIdAndDayOfWeek(groupId, dayOfWeek)
            .stream()
            .map(LessonDTO::fromEntity)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(lessons);
    }
    
    // Получить текущую пару
    @GetMapping("/current/{groupId}")
    public ResponseEntity<LessonDTO> getCurrentLesson(@PathVariable Long groupId) {
        String dayOfWeek = java.time.LocalDate.now()
            .getDayOfWeek()
            .getDisplayName(TextStyle.FULL, new Locale("ru"));
        LocalTime now = LocalTime.now();
        
        return lessonRepository
            .findCurrentLesson(groupId, dayOfWeek, now)
            .map(LessonDTO::fromEntity)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.noContent().build());
    }
    
    // Получить следующую пару
    @GetMapping("/next/{groupId}")
    public ResponseEntity<LessonDTO> getNextLesson(@PathVariable Long groupId) {
        String dayOfWeek = java.time.LocalDate.now()
            .getDayOfWeek()
            .getDisplayName(TextStyle.FULL, new Locale("ru"));
        LocalTime now = LocalTime.now();
        
        return lessonRepository
            .findNextLesson(groupId, dayOfWeek, now)
            .map(LessonDTO::fromEntity)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.noContent().build());
    }

    // Получить расписание на всю неделю
    @GetMapping("/week/{groupId}")
    public ResponseEntity<Map<String, List<LessonDTO>>> getWeekSchedule(@PathVariable Long groupId) {
        String[] days = new String[]{"Понедельник","Вторник","Среда","Четверг","Пятница","Суббота","Воскресенье"};
        Map<String, List<LessonDTO>> week = new LinkedHashMap<>();
        for (String day : days) {
            List<LessonDTO> lessons = lessonRepository.findByGroupIdAndDayOfWeek(groupId, day)
                    .stream().map(LessonDTO::fromEntity).collect(Collectors.toList());
            week.put(day, lessons);
        }
        return ResponseEntity.ok(week);
    }
    
    // Получить все пары для группы
    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<LessonDTO>> getGroupSchedule(@PathVariable Long groupId) {
        List<LessonDTO> lessons = lessonRepository
            .findByGroupId(groupId)
            .stream()
            .map(LessonDTO::fromEntity)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(lessons);
    }
}