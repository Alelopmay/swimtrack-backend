
package com.alejandroLopez.service;

import com.alejandroLopez.model.Meet;
import com.alejandroLopez.repository.MeetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MeetService {

    private final MeetRepository meetRepository;
    private final CompeticionSyncService competicionSyncService;

    public MeetService(
            MeetRepository meetRepository,
            CompeticionSyncService competicionSyncService
    ) {
        this.meetRepository = meetRepository;
        this.competicionSyncService = competicionSyncService;
    }

    /**
     * Obtener todas las competiciones.
     */
    public List<Meet> getAllMeets() {
        return meetRepository.findAll();
    }

    /**
     * Obtener toda la información de una competición.
     */
    public List<Object[]> getFullMeet(Long meetId) {
        return meetRepository.getFullMeet(meetId);
    }

    /**
     * Crear una competición desde Meet y sincronizarla
     * automáticamente con competicion_excel.
     */
    @Transactional
    public Meet save(Meet meet) {

        if (meet == null) {
            throw new RuntimeException(
                    "El Meet no puede ser nulo"
            );
        }

        if (meet.getName() == null ||
                meet.getName().trim().isEmpty()) {
            throw new RuntimeException(
                    "El nombre de la competición es obligatorio"
            );
        }

        return competicionSyncService.sincronizarDesdeMeet(meet);
    }
}
