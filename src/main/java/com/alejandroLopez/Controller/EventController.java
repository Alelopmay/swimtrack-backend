package com.alejandroLopez.Controller;

import com.alejandroLopez.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.alejandroLopez.model.Result;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;

    @Autowired
    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // Devuelve resultados (entidad) para un nadador
    @GetMapping("/swimmer/{swimmerId}")
    public ResponseEntity<List<Result>> getEventsBySwimmer(@PathVariable Long swimmerId) {
        List<Result> results = eventService.getEventsBySwimmer(swimmerId);
        return ResponseEntity.ok(results);
    }

    // Devuelve tipos de prueba (distance/stroke/gender/round/category)
    @GetMapping("/types")
    public ResponseEntity<List<Map<String, Object>>> getEventTypes() {
        return ResponseEntity.ok(eventService.getAllEventTypes());
    }
    @GetMapping("/swimmers")
    public ResponseEntity<List<Map<String, Object>>> getSwimmersByEvent(
            @RequestParam int distance,
            @RequestParam String stroke,
            @RequestParam String pool,
            @RequestParam String gender // ← 🔥 NUEVO
    ) {
        List<Map<String, Object>> data =
                eventService.getSwimmersByEvent(distance, stroke, pool, gender);

        return ResponseEntity.ok(data);
    }

}
