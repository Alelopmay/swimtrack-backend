package com.alejandroLopez.repository;

import com.alejandroLopez.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    // Buscar por externalId (mantener)
    java.util.Optional<Event> findByExternalId(String externalId);

    // Consulta nativa que devuelve filas como Object[]:
    @Query(value = """
    SELECT DISTINCT
        e.distance,
        e.stroke,
        e.gender,
        m.pool_type   -- 25 / 50
    FROM results r
    JOIN events e ON r.event_id = e.id
    JOIN meet  m ON e.meet_id = m.id
    JOIN swimmers s ON r.swimmer_id = s.id
    GROUP BY 
        e.distance,
        e.stroke,
        e.gender,
        m.pool_type
    ORDER BY 
        e.distance,
        e.stroke,
        e.gender,
        m.pool_type
    """, nativeQuery = true)
    List<Object[]> findAllEventTypes();

    @Query(value = """
SELECT DISTINCT
    s.firstname,
    s.lastname,
    s.gender,
    e.distance,
    e.stroke,
    m.pool_type,
    r.time AS swim_time
FROM results r
JOIN swimmers s ON r.swimmer_id = s.id
JOIN events e ON r.event_id = e.id
JOIN meet m ON e.meet_id = m.id
WHERE e.distance = CAST(:distance AS VARCHAR)
  AND e.stroke = :stroke
  AND m.pool_type = :pool
  AND s.gender = :gender   -- ← 🔥 FILTRO DE GÉNERO
ORDER BY r.time ASC
""", nativeQuery = true)
    List<Object[]> findSwimmersByEvent(
            @Param("distance") int distance,
            @Param("stroke") String stroke,
            @Param("pool") String pool,
            @Param("gender") String gender
    );






}
