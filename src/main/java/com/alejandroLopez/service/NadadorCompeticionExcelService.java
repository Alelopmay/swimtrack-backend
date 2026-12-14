package com.alejandroLopez.service;

import com.alejandroLopez.model.CompeticionExcel;
import com.alejandroLopez.model.NadadorCompeticionExcel;
import com.alejandroLopez.model.NadadorExcel;
import com.alejandroLopez.repository.CompeticionExcelRepository;
import com.alejandroLopez.repository.NadadorCompeticionExcelRepository;
import com.alejandroLopez.repository.NadadorExcelRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class NadadorCompeticionExcelService {

    private final NadadorCompeticionExcelRepository repository;
    private final NadadorExcelRepository nadadorRepository;
    private final CompeticionExcelRepository competicionRepository;

    /* =========================
       CONSTRUCTOR
    ========================== */
    public NadadorCompeticionExcelService(
            NadadorCompeticionExcelRepository repository,
            NadadorExcelRepository nadadorRepository,
            CompeticionExcelRepository competicionRepository) {

        this.repository = repository;
        this.nadadorRepository = nadadorRepository;
        this.competicionRepository = competicionRepository;
    }

    /* =========================
       GETTERS
    ========================== */
    public List<NadadorCompeticionExcel> findAll() {
        return repository.findAll();
    }

    public NadadorCompeticionExcel findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Relación Nadador-Competición no encontrada"));
    }

    public List<NadadorCompeticionExcel> findByCompeticion(Long competicionId) {
        return repository.findByCompeticionId(competicionId);
    }

    public List<NadadorCompeticionExcel> findByNadador(Long nadadorId) {
        return repository.findByNadadorId(nadadorId);
    }

    /* =========================
       CREATE (FIX CLAVE)
    ========================== */
    public NadadorCompeticionExcel save(NadadorCompeticionExcel nc) {

        if (nc.getNadador() == null || nc.getCompeticion() == null) {
            throw new RuntimeException("Nadador y competición son obligatorios");
        }

        // 🔒 Cargar entidades reales (MANAGED)
        NadadorExcel nadador = nadadorRepository.findById(
                nc.getNadador().getId()
        ).orElseThrow(() ->
                new RuntimeException("Nadador no encontrado")
        );

        CompeticionExcel competicion = competicionRepository.findById(
                nc.getCompeticion().getId()
        ).orElseThrow(() ->
                new RuntimeException("Competición no encontrada")
        );

        // 🛑 Evitar duplicados
        boolean exists = repository
                .existsByNadadorIdAndCompeticionId(
                        nadador.getId(),
                        competicion.getId()
                );

        if (exists) {
            throw new RuntimeException("El nadador ya está en esta competición");
        }

        nc.setNadador(nadador);
        nc.setCompeticion(competicion);

        // Valor por defecto
        if (nc.getParticipa() == null) {
            nc.setParticipa(true);
        }

        return repository.save(nc);
    }

    /* =========================
       UPDATE (CONTROLADO)
    ========================== */
    public NadadorCompeticionExcel update(Long id, NadadorCompeticionExcel data) {

        NadadorCompeticionExcel existing = findById(id);

        if (data.getParticipa() != null) {
            existing.setParticipa(data.getParticipa());
        }

        // ❗ No permitimos cambiar nadador/competición aquí
        return repository.save(existing);
    }

    /* =========================
       DELETE
    ========================== */
    public void delete(Long id) {
        repository.deleteById(id);
    }

}
