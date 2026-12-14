package com.alejandroLopez.Controller;

import com.alejandroLopez.model.Meet;
import com.alejandroLopez.service.MeetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meets")
@CrossOrigin(origins = "*")
public class MeetController {

    @Autowired
    private MeetService meetService;

    @GetMapping
    public List<Meet> getAllMeets() {
        return meetService.getAllMeets();
    }
    @GetMapping("/meet/{id}/full")
    public ResponseEntity<?> getFullMeet(@PathVariable Long id) {
        return ResponseEntity.ok(meetService.getFullMeet(id));
    }
    @PostMapping
    public ResponseEntity<Meet> create(@RequestBody Meet meet) {
        return ResponseEntity.ok(meetService.save(meet));
    }
}
