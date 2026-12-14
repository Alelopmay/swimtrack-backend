package com.alejandroLopez.repository;
import java.util.Optional;
import com.alejandroLopez.model.CompeticionExcel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompeticionExcelRepository extends JpaRepository<CompeticionExcel, Long> {

    @Query(
            value = """
        SELECT DISTINCT
            c.id               AS competicion_id,
            c.nombre           AS competicion_nombre,
            c.fecha            AS competicion_fecha,

            nc.id              AS nadador_competicion_id,
            nc.participa       AS participa,

            n.id               AS nadador_id,
            n.nombre           AS nadador_nombre,
            n.sexo             AS nadador_sexo,
            n.tipo_licencia    AS tipo_licencia,
            n.fecha_nacimiento AS fecha_nacimiento,

            p.id               AS prueba_id,
            p.nombre           AS prueba_nombre

        FROM competicion_excel c
        JOIN nadador_competicion_excel nc
            ON nc.competicion_id = c.id
        JOIN nadador_excel n
            ON n.id = nc.nadador_id

        LEFT JOIN nadador_prueba_excel np
            ON np.nadador_id = n.id

        LEFT JOIN prueba_excel p
            ON p.id = np.prueba_id

        WHERE c.id = :competicionId

        ORDER BY
            n.nombre,
            p.nombre
    """,
            nativeQuery = true
    )
    List<Object[]> findCompeticionNadadoresPruebas(
            @Param("competicionId") Long competicionId
    );

    Optional<CompeticionExcel> findFirstByNombreIgnoreCase(String nombre);
}