
package com.alejandroLopez.service;

import com.alejandroLopez.model.NadadorExcel;
import com.alejandroLopez.model.Swimmer;
import com.alejandroLopez.repository.NadadorExcelRepository;
import com.alejandroLopez.repository.SwimmerRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class NadadorSyncService {

    private final NadadorExcelRepository excelRepository;
    private final SwimmerRepository swimmerRepository;
    private final JdbcTemplate jdbcTemplate;

    public NadadorSyncService(
            NadadorExcelRepository excelRepository,
            SwimmerRepository swimmerRepository,
            JdbcTemplate jdbcTemplate
    ) {
        this.excelRepository = excelRepository;
        this.swimmerRepository = swimmerRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    // =====================================================
    // SINCRONIZAR DESDE EXCEL
    // =====================================================

    @Transactional
    public NadadorExcel sincronizarDesdeExcel(NadadorExcel datos) {

        validarExcel(datos);

        String nombre = normalizarNombre(datos.getNombre());
        String sexo = normalizarSexo(datos.getSexo());
        LocalDate fecha = datos.getFechaNacimiento();

        datos.setNombre(nombre);
        datos.setSexo(sexo);

        // Si es una actualización, conservar el ID existente.
        if (datos.getId() != null) {

            NadadorExcel excel = excelRepository.findById(datos.getId())
                    .orElseThrow(() ->
                            new RuntimeException("Nadador Excel no encontrado"));

            excel.setNombre(nombre);
            excel.setSexo(sexo);
            excel.setTipoLicencia(datos.getTipoLicencia());
            excel.setFechaNacimiento(fecha);

            excelRepository.saveAndFlush(excel);

            Optional<Swimmer> swimmerOpt =
                    swimmerRepository.findById(excel.getId());

            if (swimmerOpt.isPresent()) {
                actualizarSwimmer(swimmerOpt.get(), excel);
            } else {
                comprobarQueNoExisteOtroSwimmer(nombre, sexo, fecha, null);
                insertarSwimmerDesdeExcel(excel);
            }

            return excelRepository.findById(excel.getId()).orElseThrow();
        }

        // Buscar un nadador LENEX que ya exista.
        List<Long> swimmerIds =
                buscarSwimmerPorIdentidad(nombre, sexo, fecha);

        comprobarUnicoResultado(swimmerIds, nombre);

        if (!swimmerIds.isEmpty()) {

            Long id = swimmerIds.get(0);

            if (excelRepository.existsById(id)) {
                throw new RuntimeException(
                        "El ID " + id +
                                " ya está ocupado en Excel."
                );
            }

            insertarExcelConId(id, nombre, sexo,
                    datos.getTipoLicencia(), fecha);

            return excelRepository.findById(id).orElseThrow();
        }

        // No existe: crear Excel y Swimmer con el mismo ID.
        NadadorExcel guardado = excelRepository.saveAndFlush(datos);

        insertarSwimmerDesdeExcel(guardado);

        return excelRepository.findById(guardado.getId()).orElseThrow();
    }

    // =====================================================
    // SINCRONIZAR DESDE LENEX
    // =====================================================

    @Transactional
    public Swimmer sincronizarDesdeLenex(Swimmer datos) {

        if (datos == null) {
            throw new RuntimeException("El nadador LENEX no puede ser nulo");
        }

        String nombre = normalizarNombre(
                datos.getFirstname() + " " + datos.getLastname()
        );

        String sexo = normalizarSexo(datos.getGender());
        LocalDate fecha = convertirFecha(datos.getBirthdate());

        // 1. Buscar primero por identificador externo LENEX.
        Optional<Swimmer> swimmerOpt =
                datos.getExternalId() == null
                        ? Optional.empty()
                        : swimmerRepository.findByExternalId(
                        datos.getExternalId()
                );

        // 2. Si no existe por externalId, buscar por identidad.
        if (swimmerOpt.isEmpty()) {

            List<Long> ids =
                    buscarSwimmerPorIdentidad(nombre, sexo, fecha);

            comprobarUnicoResultado(ids, nombre);

            if (!ids.isEmpty()) {
                swimmerOpt = swimmerRepository.findById(ids.get(0));
            }
        }

        // 3. Buscar Excel por identidad.
        List<Long> excelIds =
                buscarExcelPorIdentidad(nombre, sexo, fecha);

        comprobarUnicoResultado(excelIds, nombre);

        if (swimmerOpt.isPresent()) {

            Swimmer existente = swimmerOpt.get();

            if (!excelIds.isEmpty()
                    && !excelIds.get(0).equals(existente.getId())) {

                throw errorIds(nombre, excelIds.get(0), existente.getId());
            }

            if (!excelRepository.existsById(existente.getId())) {
                insertarExcelConId(
                        existente.getId(),
                        nombre,
                        sexo,
                        null,
                        fecha
                );
            }

            actualizarDatosLenex(existente, datos);

            return swimmerRepository.saveAndFlush(existente);
        }

        // 4. Existe Excel, pero falta Swimmer.
        if (!excelIds.isEmpty()) {

            Long id = excelIds.get(0);

            if (swimmerRepository.existsById(id)) {
                throw new RuntimeException(
                        "El ID " + id +
                                " ya está ocupado en Swimmer."
                );
            }

            insertarSwimmerConId(id, datos);

            return swimmerRepository.findById(id).orElseThrow();
        }

        // 5. No existe en ninguna tabla.
        Swimmer nuevo = new Swimmer();
        actualizarDatosLenex(nuevo, datos);

        Swimmer guardado = swimmerRepository.saveAndFlush(nuevo);

        insertarExcelConId(
                guardado.getId(),
                nombre,
                sexo,
                null,
                fecha
        );

        return swimmerRepository.findById(guardado.getId()).orElseThrow();
    }

    // =====================================================
    // ACTUALIZAR DATOS LENEX
    // =====================================================

    private void actualizarDatosLenex(
            Swimmer existente,
            Swimmer datos
    ) {

        if (datos.getFirstname() != null
                && !datos.getFirstname().isBlank()) {
            existente.setFirstname(datos.getFirstname().trim());
        }

        if (datos.getLastname() != null
                && !datos.getLastname().isBlank()) {
            existente.setLastname(datos.getLastname().trim());
        }

        if (datos.getBirthdate() != null
                && !datos.getBirthdate().isBlank()) {
            existente.setBirthdate(datos.getBirthdate().trim());
        }

        if (datos.getGender() != null
                && !datos.getGender().isBlank()) {
            existente.setGender(datos.getGender().trim());
        }

        if (datos.getExternalId() != null
                && !datos.getExternalId().isBlank()) {
            existente.setExternalId(datos.getExternalId());
        }

        if (datos.getClub() != null) {
            existente.setClub(datos.getClub());
        }
    }

    // =====================================================
    // ACTUALIZAR SWIMMER DESDE EXCEL
    // =====================================================

    private void actualizarSwimmer(
            Swimmer swimmer,
            NadadorExcel excel
    ) {

        String[] partes = separarNombre(excel.getNombre());

        swimmer.setFirstname(partes[0]);
        swimmer.setLastname(partes[1]);
        swimmer.setGender(excel.getSexo());

        swimmer.setBirthdate(
                excel.getFechaNacimiento() != null
                        ? excel.getFechaNacimiento().toString()
                        : null
        );

        swimmerRepository.saveAndFlush(swimmer);
    }

    // =====================================================
    // INSERTAR SWIMMER CON ID DE EXCEL
    // =====================================================

    private void insertarSwimmerDesdeExcel(NadadorExcel excel) {

        String[] partes = separarNombre(excel.getNombre());

        insertarSwimmerSQL(
                excel.getId(),
                partes[0],
                partes[1],
                excel.getFechaNacimiento() != null
                        ? excel.getFechaNacimiento().toString()
                        : null,
                excel.getSexo(),
                null,
                null
        );
    }

    private void insertarSwimmerConId(Long id, Swimmer datos) {

        insertarSwimmerSQL(
                id,
                datos.getFirstname(),
                datos.getLastname(),
                datos.getBirthdate(),
                datos.getGender(),
                datos.getExternalId(),
                datos.getClub() != null ? datos.getClub().getId() : null
        );
    }

    private void insertarSwimmerSQL(
            Long id,
            String firstname,
            String lastname,
            String birthdate,
            String gender,
            String externalId,
            Long clubId
    ) {

        jdbcTemplate.update("""
                INSERT INTO swimmers
                (id, firstname, lastname, birthdate, gender, external_id, club_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                id,
                firstname,
                lastname,
                birthdate,
                gender,
                externalId,
                clubId
        );

        actualizarSecuencia("swimmers");
    }

    // =====================================================
    // INSERTAR EXCEL CON ID EXISTENTE
    // =====================================================

    private void insertarExcelConId(
            Long id,
            String nombre,
            String sexo,
            String tipoLicencia,
            LocalDate fecha
    ) {

        jdbcTemplate.update("""
                INSERT INTO nadador_excel
                (id, nombre, sexo, tipo_licencia, fecha_nacimiento)
                VALUES (?, ?, ?, ?, ?)
                """,
                id,
                nombre,
                sexo,
                tipoLicencia,
                fecha
        );

        actualizarSecuencia("nadador_excel");
    }

    // =====================================================
    // BUSCAR POR IDENTIDAD
    // =====================================================

    private List<Long> buscarExcelPorIdentidad(
            String nombre,
            String sexo,
            LocalDate fecha
    ) {

        String sql = """
                SELECT id
                FROM nadador_excel
                WHERE LOWER(REGEXP_REPLACE(TRIM(nombre), '\\s+', ' ', 'g'))
                    = LOWER(?)
                AND UPPER(TRIM(sexo)) = UPPER(?)
                """;

        if (fecha == null) {
            sql += " AND fecha_nacimiento IS NULL";
            return jdbcTemplate.query(
                    sql,
                    (rs, rowNum) -> rs.getLong("id"),
                    nombre,
                    sexo
            );
        }

        sql += " AND fecha_nacimiento = ?";

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> rs.getLong("id"),
                nombre,
                sexo,
                fecha
        );
    }

    private List<Long> buscarSwimmerPorIdentidad(
            String nombre,
            String sexo,
            LocalDate fecha
    ) {

        String sql = """
                SELECT id
                FROM swimmers
                WHERE LOWER(REGEXP_REPLACE(
                    TRIM(CONCAT(COALESCE(firstname, ''), ' ',
                    COALESCE(lastname, ''))),
                    '\\s+', ' ', 'g'
                )) = LOWER(?)
                AND UPPER(TRIM(COALESCE(gender, ''))) = UPPER(?)
                """;

        if (fecha == null) {
            sql += " AND (birthdate IS NULL OR TRIM(birthdate) = '')";

            return jdbcTemplate.query(
                    sql,
                    (rs, rowNum) -> rs.getLong("id"),
                    nombre,
                    sexo
            );
        }

        sql += " AND TRIM(birthdate) = ?";

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> rs.getLong("id"),
                nombre,
                sexo,
                fecha.toString()
        );
    }

    // =====================================================
    // VALIDACIONES
    // =====================================================

    private void validarExcel(NadadorExcel datos) {

        if (datos == null) {
            throw new RuntimeException("El nadador no puede ser nulo");
        }

        if (datos.getNombre() == null || datos.getNombre().isBlank()) {
            throw new RuntimeException("El nombre es obligatorio");
        }

        if (datos.getSexo() == null || datos.getSexo().isBlank()) {
            throw new RuntimeException("El sexo es obligatorio");
        }
    }

    private void comprobarUnicoResultado(
            List<Long> ids,
            String nombre
    ) {

        if (ids.size() > 1) {
            throw new RuntimeException(
                    "Hay varios nadadores con la misma identidad: "
                            + nombre
                            + ". No se ha realizado la sincronización."
            );
        }
    }

    private void comprobarQueNoExisteOtroSwimmer(
            String nombre,
            String sexo,
            LocalDate fecha,
            Long idIgnorado
    ) {

        List<Long> ids = buscarSwimmerPorIdentidad(nombre, sexo, fecha);

        ids.removeIf(id -> id.equals(idIgnorado));

        if (!ids.isEmpty()) {
            throw new RuntimeException(
                    "Ya existe otro nadador con esa identidad. "
                            + "No se han modificado los ID."
            );
        }
    }

    private RuntimeException errorIds(
            String nombre,
            Long idExcel,
            Long idSwimmer
    ) {

        return new RuntimeException(
                "El nadador '" + nombre
                        + "' tiene IDs diferentes. Excel: "
                        + idExcel + ", Swimmer: " + idSwimmer
                        + ". No se han modificado los datos."
        );
    }

    // =====================================================
    // NORMALIZACIÓN
    // =====================================================

    private String normalizarNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new RuntimeException("El nombre es obligatorio");
        }

        return nombre.trim().replaceAll("\\s+", " ");
    }

    private String normalizarSexo(String sexo) {

        if (sexo == null || sexo.isBlank()) {
            throw new RuntimeException("El sexo es obligatorio");
        }

        return sexo.trim().toUpperCase();
    }

    private String[] separarNombre(String nombre) {

        String limpio = normalizarNombre(nombre);
        int posicion = limpio.indexOf(' ');

        if (posicion < 0) {
            return new String[]{limpio, ""};
        }

        return new String[]{
                limpio.substring(0, posicion),
                limpio.substring(posicion + 1)
        };
    }

    private LocalDate convertirFecha(String fecha) {

        if (fecha == null || fecha.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(fecha.trim());
        } catch (Exception e) {
            return null;
        }
    }

    // =====================================================
    // ACTUALIZAR SECUENCIAS
    // =====================================================

    private void actualizarSecuencia(String tabla) {

        if (!tabla.equals("swimmers")
                && !tabla.equals("nadador_excel")) {
            throw new IllegalArgumentException("Tabla no permitida");
        }

        String sql = """
                SELECT setval(
                    pg_get_serial_sequence(?, 'id'),
                    COALESCE((SELECT MAX(id) FROM %s), 1),
                    EXISTS(SELECT 1 FROM %s)
                )
                """.formatted(tabla, tabla);

        jdbcTemplate.queryForObject(sql, Long.class, tabla);
    }
}
