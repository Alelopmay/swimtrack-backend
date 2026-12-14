package com.alejandroLopez.repository;

import com.alejandroLopez.model.NadadorCompeticionExcel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NadadorCompeticionExcelRepository
        extends JpaRepository<NadadorCompeticionExcel, Long> {

    // Opcional: obtener nadadores por competición
    List<NadadorCompeticionExcel> findByCompeticionId(Long competicionId);

    // Opcional: obtener competiciones de un nadador
    List<NadadorCompeticionExcel> findByNadadorId(Long nadadorId);
    boolean existsByNadadorIdAndCompeticionId(Long nadadorId, Long competicionId);
}
