package ru.etu.schedulebot.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.etu.schedulebot.dto.LessonDto;
import ru.etu.schedulebot.model.Lesson;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class EtuApiClient {

    private final RestTemplate restTemplate;

    @Value("${etu.api.base-url}")
    private String baseUrl;

    public List<Lesson> fetchSchedule(String group, LocalDate start, LocalDate end) {
        String url = String.format("%s/schedule?group=%s&start_date=%s&end_date=%s",
                baseUrl, group, start, end);

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.set("User-Agent", "ETU-Schedule-Bot/1.0");

        HttpEntity<?> entity = new HttpEntity<>(headers);
        ResponseEntity<LessonDto[]> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, LessonDto[].class);

        if (response.getBody() == null) {
            return List.of();
        }

        return Arrays.stream(response.getBody())
                .map(this::toModel)
                .collect(Collectors.toList());
    }

    private Lesson toModel(LessonDto dto) {
        return new Lesson(
                dto.getSubject(),
                dto.getDayOfWeek(),
                LocalTime.parse(dto.getStartAt()),
                dto.getEndAt(),
                dto.getLocation(),
                dto.getLecturer(),
                dto.getWeekType()
        );
    }
}