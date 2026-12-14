package com.alejandroLopez.service;

import com.alejandroLopez.model.Swimmer;
import com.alejandroLopez.repository.SwimmerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SwimmerService {

    private final SwimmerRepository swimmerRepository;

    public SwimmerService(SwimmerRepository swimmerRepository) {
        this.swimmerRepository = swimmerRepository;
    }

    public List<Swimmer> findAll() {
        return swimmerRepository.findAll();
    }

    public Swimmer findById(Long id) {
        return swimmerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Swimmer not found"));
    }
    public List<Swimmer> getSwimmersByClub(String clubName) {
        return swimmerRepository.findByClubName(clubName);
    }
}
