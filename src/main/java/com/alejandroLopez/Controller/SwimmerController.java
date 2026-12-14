package com.alejandroLopez.Controller;

import com.alejandroLopez.model.Swimmer;
import com.alejandroLopez.service.SwimmerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/swimmers")
@CrossOrigin(origins = "*")
public class SwimmerController {

    private final SwimmerService swimmerService;

    public SwimmerController(SwimmerService swimmerService) {
        this.swimmerService = swimmerService;
    }

    @GetMapping
    public List<Swimmer> getAllSwimmers() {
        return swimmerService.findAll();
    }

    @GetMapping("/{id}")
    public Swimmer getSwimmerById(@PathVariable Long id) {
        return swimmerService.findById(id);
    }
    @GetMapping("/club/{name}")
    public List<Swimmer> getSwimmersByClub(@PathVariable String clubName) {
        return swimmerService.getSwimmersByClub(clubName);
    }
}
