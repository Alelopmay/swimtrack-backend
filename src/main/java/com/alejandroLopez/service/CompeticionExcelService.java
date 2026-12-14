
package com.alejandroLopez.service;

import com.alejandroLopez.model.CompeticionExcel;
import com.alejandroLopez.repository.CompeticionExcelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompeticionExcelService {

    private final CompeticionExcelRepository competicionRepository;
    private final CompeticionSyncService competicionSyncService;

    public CompeticionExcelService(
            CompeticionExcelRepository competicionRepository,
            CompeticionSyncService competicionSyncService
    ) {
        this.competicionRepository = competicionRepository;
        this.competicionSyncService = competicionSyncService;
    }

    public List<CompeticionExcel> findAll() {
        return competicionRepository.findAll();
    }

    public CompeticionExcel findById(Long id) {
        return competicionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Competición no encontrada: " + id));
    }

    /**
     * Crea la competición en Excel y en Meet.
     * Ambas tablas tendrán exactamente el mismo ID.
     */
    @Transactional
    public CompeticionExcel save(CompeticionExcel competicion) {

        if (competicion == null) {
            throw new RuntimeException("La competición no puede ser nula");
        }

        if (competicion.getNombre() == null ||
                competicion.getNombre().trim().isEmpty()) {
            throw new RuntimeException("El nombre de la competición es obligatorio");
        }

        return competicionSyncService.sincronizarDesdeExcel(competicion);
    }

    @Transactional
    public CompeticionExcel update(
            Long id,
            CompeticionExcel competicion
    ) {
        CompeticionExcel existente = findById(id);

        if (competicion.getNombre() == null ||
                competicion.getNombre().trim().isEmpty()) {
            throw new RuntimeException("El nombre de la competición es obligatorio");
        }

        existente.setNombre(competicion.getNombre().trim());
        existente.setFecha(competicion.getFecha());

        return competicionRepository.save(existente);
    }

    @Transactional
    public void delete(Long id) {
        competicionRepository.deleteById(id);
    }

    public List<Object[]> getCompeticionNadadoresPruebas(
            Long competicionId
    ) {
        return competicionRepository
                .findCompeticionNadadoresPruebas(competicionId);
    }
}
