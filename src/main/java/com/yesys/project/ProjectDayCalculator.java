package com.yesys.project;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Inclusive construction dates; holidays from https://github.com/hyunbinseo/holidays-kr. */
public final class ProjectDayCalculator {
    private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Map<Integer, CachedHolidays> CACHE = new HashMap<>();
    private record CachedHolidays(Set<LocalDate> dates, long expiresAt) {}

    public static Map<String, Integer> calculate(String from, String to) {
        Map<String, Integer> result = new HashMap<>();
        result.put("constDays", null);
        result.put("workDays", null);
        if (from == null || from.isBlank() || to == null || to.isBlank()) return result;
        LocalDate start;
        LocalDate end;
        try {
            start = LocalDate.parse(from);
            end = LocalDate.parse(to);
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "공사일자는 YYYY-MM-DD 형식으로 입력하세요.");
        }
        validateRange(start, end);
        Set<LocalDate> holidays = new HashSet<>();
        for (int year = start.getYear(); year <= end.getYear(); year++) holidays.addAll(holidays(year));
        return countDays(start, end, holidays);
    }

    static void validateRange(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "공사종료일은 공사시작일 이후여야 합니다.");
        if (ChronoUnit.DAYS.between(start, end) > 3660) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "공사기간은 10년 이내로 입력하세요.");
    }

    public static Map<String, Integer> countDays(LocalDate start, LocalDate end, Set<LocalDate> holidays) {
        validateRange(start, end);
        int total = Math.toIntExact(ChronoUnit.DAYS.between(start, end) + 1);
        int working = 0;
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            if (date.getDayOfWeek() != DayOfWeek.SATURDAY && date.getDayOfWeek() != DayOfWeek.SUNDAY && !holidays.contains(date)) working++;
        }
        return Map.of("constDays", total, "workDays", working);
    }

    private static synchronized Set<LocalDate> holidays(int year) {
        CachedHolidays cached = CACHE.get(year);
        if (cached != null && cached.expiresAt() > System.currentTimeMillis()) return cached.dates();
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://holidays.hyunbin.page/" + year + ".json"))
                .timeout(Duration.ofSeconds(10)).GET().build();
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString(java.nio.charset.StandardCharsets.UTF_8));
            if (response.statusCode() != 200) throw new IOException("Holiday HTTP status: " + response.statusCode());
            JsonNode data = JSON.readTree(response.body());
            if (data == null || !data.isObject() || data.isEmpty()) throw new IOException("Missing holiday data");
            Set<LocalDate> dates = new HashSet<>();
            var fields = data.fields();
            while (fields.hasNext()) {
                var entry = fields.next();
                LocalDate date = LocalDate.parse(entry.getKey());
                if (date.getYear() != year || !entry.getValue().isArray() || entry.getValue().isEmpty()) throw new IOException("Invalid holiday data");
                dates.add(date);
            }
            if (!dates.contains(LocalDate.of(year, 1, 1)) || !dates.contains(LocalDate.of(year, 12, 25))) throw new IOException("Incomplete holiday year");
            Set<LocalDate> immutable = Set.copyOf(dates);
            CACHE.put(year, new CachedHolidays(immutable, System.currentTimeMillis() + Duration.ofHours(1).toMillis()));
            return immutable;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable(year, e);
        } catch (IOException | DateTimeParseException e) {
            throw unavailable(year, e);
        }
    }

    private static ResponseStatusException unavailable(int year, Exception cause) {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, year + "년 공휴일 정보를 조회하지 못했습니다. 잠시 후 다시 시도하세요.", cause);
    }
}