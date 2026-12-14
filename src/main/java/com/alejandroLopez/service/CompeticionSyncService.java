

package com.alejandroLopez.service;

import com.alejandroLopez.model.CompeticionExcel;
import com.alejandroLopez.model.Meet;
import com.alejandroLopez.repository.CompeticionExcelRepository;
import com.alejandroLopez.repository.MeetRepository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class CompeticionSyncService {

    private final CompeticionExcelRepository competicionExcelRepository;
    private final MeetRepository meetRepository;
    private final JdbcTemplate jdbcTemplate;

    public CompeticionSyncService(
            CompeticionExcelRepository competicionExcelRepository,
            MeetRepository meetRepository,
            JdbcTemplate jdbcTemplate
    ) {
        this.competicionExcelRepository = competicionExcelRepository;
        this.meetRepository = meetRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    // =====================================================
    // CREAR / SINCRONIZAR DESDE EXCEL
    // =====================================================

    @Transactional
    public CompeticionExcel sincronizarDesdeExcel(CompeticionExcel competicion) {

        if (competicion == null) {
            throw new RuntimeException("La competición no puede ser nula");
        }

        String nombre = normalizarNombre(competicion.getNombre());

        bloquearNombre(nombre);

        Optional<CompeticionExcel> excelOpt =
                buscarExcelPorNombre(nombre);

        Optional<Meet> meetOpt =
                buscarMeetPorNombre(nombre);

        // Existe en ambas tablas.
        if (excelOpt.isPresent() && meetOpt.isPresent()) {

            comprobarMismoId(
                    excelOpt.get().getId(),
                    meetOpt.get().getId(),
                    nombre
            );

            return excelOpt.get();
        }

        // Existe en Excel, pero no en Meet.
        if (excelOpt.isPresent()) {

            CompeticionExcel excel = excelOpt.get();

            insertarMeetSiNoExiste(excel);

            return competicionExcelRepository
                    .findById(excel.getId())
                    .orElseThrow();
        }

        // Existe en Meet, pero no en Excel.
        if (meetOpt.isPresent()) {

            Meet meet = meetOpt.get();

            insertarExcelSiNoExiste(
                    meet.getId(),
                    nombre,
                    obtenerFecha(meet.getStartDate())
            );

            return competicionExcelRepository
                    .findById(meet.getId())
                    .orElseThrow();
        }

        // No existe en ninguna tabla.
        // Crear primero en Excel.
        CompeticionExcel nueva = new CompeticionExcel();
        nueva.setNombre(nombre);
        nueva.setFecha(competicion.getFecha());

        CompeticionExcel guardada =
                competicionExcelRepository.saveAndFlush(nueva);

        // Crear Meet con el mismo ID.
        insertarMeet(
                guardada.getId(),
                nombre,
                competicion.getFecha() != null
                        ? competicion.getFecha().toString()
                        : null
        );

        return competicionExcelRepository
                .findById(guardada.getId())
                .orElseThrow();
    }

    // =====================================================
    // CREAR / SINCRONIZAR DESDE MEET (LENEX)
    // =====================================================

    @Transactional
    public Meet sincronizarDesdeMeet(Meet meet) {

        if (meet == null) {
            throw new RuntimeException("El Meet no puede ser nulo");
        }

        String nombre = normalizarNombre(meet.getName());

        bloquearNombre(nombre);

        Optional<Meet> meetOpt =
                buscarMeetPorNombre(nombre);

        Optional<CompeticionExcel> excelOpt =
                buscarExcelPorNombre(nombre);

        // ---------------------------------------------
        // EXISTE EN AMBAS TABLAS
        // ---------------------------------------------

        if (meetOpt.isPresent() && excelOpt.isPresent()) {

            Meet existente = meetOpt.get();
            CompeticionExcel excel = excelOpt.get();

            comprobarMismoId(
                    existente.getId(),
                    excel.getId(),
                    nombre
            );

            completarMeetConLenex(existente, meet);

            return meetRepository.saveAndFlush(existente);
        }

        // ---------------------------------------------
        // EXISTE MEET, PERO FALTA EXCEL
        // ---------------------------------------------

        if (meetOpt.isPresent()) {

            Meet existente = meetOpt.get();

            completarMeetConLenex(existente, meet);

            existente = meetRepository.saveAndFlush(existente);

            insertarExcelSiNoExiste(
                    existente.getId(),
                    nombre,
                    obtenerFecha(existente.getStartDate())
            );

            return existente;
        }

        // ---------------------------------------------
        // EXISTE EXCEL, PERO FALTA MEET
        // ---------------------------------------------

        if (excelOpt.isPresent()) {

            CompeticionExcel excel = excelOpt.get();

            insertarMeetSiNoExiste(excel);

            Meet existente = meetRepository
                    .findById(excel.getId())
                    .orElseThrow();

            completarMeetConLenex(existente, meet);

            return meetRepository.saveAndFlush(existente);
        }

        // ---------------------------------------------
        // NO EXISTE EN NINGUNA TABLA
        // ---------------------------------------------

        Meet nuevo = new Meet(
                nombre,
                meet.getCity(),
                meet.getNation(),
                meet.getStartDate(),
                meet.getEndDate(),
                meet.getPoolType()
        );

        Meet guardado = meetRepository.saveAndFlush(nuevo);

        insertarExcelSiNoExiste(
                guardado.getId(),
                nombre,
                obtenerFecha(guardado.getStartDate())
        );

        return meetRepository
                .findById(guardado.getId())
                .orElseThrow();
    }

    // =====================================================
    // COMPLETAR MEET CON LOS DATOS DEL LENEX
    // =====================================================

    private void completarMeetConLenex(
            Meet existente,
            Meet datosLenex
    ) {

        if (datosLenex.getName() != null
                && !datosLenex.getName().isBlank()) {
            existente.setName(datosLenex.getName().trim());
        }

        if (datosLenex.getCity() != null
                && !datosLenex.getCity().isBlank()) {
            existente.setCity(datosLenex.getCity().trim());
        }

        if (datosLenex.getNation() != null
                && !datosLenex.getNation().isBlank()) {
            existente.setNation(datosLenex.getNation().trim());
        }

        if (datosLenex.getStartDate() != null
                && !datosLenex.getStartDate().isBlank()) {
            existente.setStartDate(datosLenex.getStartDate().trim());
        }

        if (datosLenex.getEndDate() != null
                && !datosLenex.getEndDate().isBlank()) {
            existente.setEndDate(datosLenex.getEndDate().trim());
        }

        if (datosLenex.getPoolType() != null
                && !datosLenex.getPoolType().isBlank()) {
            existente.setPoolType(datosLenex.getPoolType().trim());
        }
    }

    // =====================================================
    // INSERTAR EN MEET
    // =====================================================

    private void insertarMeetSiNoExiste(CompeticionExcel excel) {

        Long id = excel.getId();

        if (meetRepository.existsById(id)) {
            throw new RuntimeException(
                    "El ID " + id
                            + " ya está ocupado en Meet por otra competición"
            );
        }

        String fecha = excel.getFecha() != null
                ? excel.getFecha().toString()
                : null;

        insertarMeet(
                id,
                excel.getNombre(),
                fecha
        );
    }

    private void insertarMeet(
            Long id,
            String nombre,
            String fecha
    ) {

        if (meetRepository.existsById(id)) {
            throw new RuntimeException(
                    "No se puede insertar en Meet. El ID "
                            + id + " ya está ocupado."
            );
        }

        jdbcTemplate.update("""
                INSERT INTO meet
                (id, name, city, nation, start_date, end_date, pool_type)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                id,
                nombre,
                null,
                null,
                fecha,
                null,
                null
        );

        actualizarSecuencia("meet");
    }

    // =====================================================
    // INSERTAR EN EXCEL
    // =====================================================

    private void insertarExcelSiNoExiste(
            Long id,
            String nombre,
            LocalDate fecha
    ) {

        if (competicionExcelRepository.existsById(id)) {
            throw new RuntimeException(
                    "El ID " + id
                            + " ya está ocupado en Excel por otra competición"
            );
        }

        jdbcTemplate.update("""
                INSERT INTO competicion_excel
                (id, nombre, fecha)
                VALUES (?, ?, ?)
                """,
                id,
                nombre,
                fecha
        );

        actualizarSecuencia("competicion_excel");
    }

    // =====================================================
    // BUSCAR COMPETICIÓN EXCEL POR NOMBRE
    // =====================================================

    private Optional<CompeticionExcel> buscarExcelPorNombre(
            String nombre
    ) {

        List<Long> ids = jdbcTemplate.query("""
                SELECT id
                FROM competicion_excel
                WHERE LOWER(TRIM(nombre)) = LOWER(TRIM(?))
                LIMIT 1
                """,
                (rs, rowNum) -> rs.getLong("id"),
                nombre
        );

        if (ids.isEmpty()) {
            return Optional.empty();
        }

        return competicionExcelRepository.findById(ids.get(0));
    }

    // =====================================================
    // BUSCAR MEET POR NOMBRE
    // =====================================================

    private Optional<Meet> buscarMeetPorNombre(String nombre) {

        List<Long> ids = jdbcTemplate.query("""
                SELECT id
                FROM meet
                WHERE LOWER(TRIM(name)) = LOWER(TRIM(?))
                LIMIT 1
                """,
                (rs, rowNum) -> rs.getLong("id"),
                nombre
        );

        if (ids.isEmpty()) {
            return Optional.empty();
        }

        return meetRepository.findById(ids.get(0));
    }

    // =====================================================
    // COMPROBAR QUE LOS ID COINCIDEN
    // =====================================================

    private void comprobarMismoId(
            Long idExcel,
            Long idMeet,
            String nombre
    ) {

        if (!idExcel.equals(idMeet)) {

            throw new RuntimeException(
                    "La competición '" + nombre
                            + "' existe en ambas tablas, pero tiene IDs diferentes. "
                            + "Excel: " + idExcel
                            + ", Meet: " + idMeet
                            + ". No se han modificado los datos."
            );
        }
    }

    // =====================================================
    // NORMALIZAR NOMBRE
    // =====================================================

    private String normalizarNombre(String nombre) {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new RuntimeException(
                    "El nombre de la competición es obligatorio"
            );
        }

        return nombre.trim().replaceAll("\\s+", " ");
    }

    // =====================================================
    // CONVERTIR FECHA
    // =====================================================

    private LocalDate obtenerFecha(String fecha) {

        if (fecha == null || fecha.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(fecha.trim());
        } catch (Exception e) {
            throw new RuntimeException(
                    "La fecha del Meet no tiene formato válido: " + fecha
            );
        }
    }

    // =====================================================
    // BLOQUEAR CREACIONES SIMULTÁNEAS
    // =====================================================

    private void bloquearNombre(String nombre) {

        jdbcTemplate.queryForObject(
                "SELECT pg_advisory_xact_lock(hashtext(LOWER(TRIM(?))))",
                Object.class,
                nombre
        );
    }

    // =====================================================
    // ACTUALIZAR SECUENCIAS POSTGRESQL
    // =====================================================

    private void actualizarSecuencia(String tabla) {

        if (!tabla.equals("meet")
                && !tabla.equals("competicion_excel")) {
            throw new IllegalArgumentException(
                    "Nombre de tabla no permitido"
            );
        }

        String sql = """
                SELECT setval(
                    pg_get_serial_sequence(?, 'id'),
                    COALESCE((SELECT MAX(id) FROM %s), 1),
                    EXISTS(SELECT 1 FROM %s)
                )
                """.formatted(tabla, tabla);

        jdbcTemplate.queryForObject(
                sql,
                Long.class,
                tabla
        );
    }
}
