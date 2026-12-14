package com.alejandroLopez.service;

import com.alejandroLopez.model.Result;
import com.alejandroLopez.repository.EventRepository;
import com.alejandroLopez.repository.ResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EventService {

    private final ResultRepository resultRepository;
    private final EventRepository eventRepository;

    @Autowired
    public EventService(ResultRepository resultRepository, EventRepository eventRepository) {
        this.resultRepository = resultRepository;
        this.eventRepository = eventRepository;
    }

    // Mantengo el método que ya usabas
    public List<Result> getEventsBySwimmer(Long swimmerId) {
        return resultRepository.findResultsBySwimmerId(swimmerId);
    }

    // Devuelve lista de maps con distance, stroke, gender, round, category
    public List<Map<String, Object>> getAllEventTypes() {

        List<Object[]> rows = eventRepository.findAllEventTypes();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Object[] r : rows) {

            Map<String, Object> map = new HashMap<>();

            map.put("distance", r[0]);
            map.put("stroke", r[1]);
            map.put("gender", r[2]);
            map.put("poolType", r[3]); // SOLO 4 CAMPOS

            result.add(map);
        }

        return result;
    }

    // ----------------------------------------------------
    // Cálculo de categoría por edad (si no viene en SQL)
    // ----------------------------------------------------
    private String calculateCategory(LocalDate birthDate) {
        if (birthDate == null) return "Desconocida";

        int years = Period.between(birthDate, LocalDate.now()).getYears();

        if (years < 10) return "Prebenjamín";
        if (years < 12) return "Benjamín";
        if (years < 14) return "Alevín";
        if (years < 16) return "Infantil";
        if (years < 18) return "Junior";
        return "Senior";
    }
    public List<Map<String, Object>> getSwimmersByEvent(int distance, String stroke, String pool, String gender) {

        List<Object[]> rows = eventRepository.findSwimmersByEvent(distance, stroke, pool, gender);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Object[] r : rows) {
            Map<String, Object> map = new HashMap<>();

            map.put("firstname", r[0]);
            map.put("lastname", r[1]);
            map.put("gender", r[2]);
            map.put("distance", r[3]);
            map.put("stroke", r[4]);
            map.put("poolType", r[5]);
            map.put("swimTime", r[6]);

            result.add(map);
        }

        return result;
    }


}
