package com.alejandroLopez.repository;

import com.alejandroLopez.model.Result;
import com.alejandroLopez.model.ResultSplit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ResultRepository extends JpaRepository<Result, Long> {

    Optional<Result> findByExternalId(String externalId);

    @Query("SELECT r FROM Result r " +
            "JOIN FETCH r.event e " +
            "JOIN FETCH e.meet m " +
            "WHERE r.swimmer.id = :swimmerId")
    List<Result> findResultsBySwimmerId(@Param("swimmerId") Long swimmerId);
    @Query(value = """
    SELECT
        r.id AS result_id,
        r.time,
        r.heat,
        r.lane,
        r.rank,
        r.dsq,
        r.external_id AS result_external_id,

        e.id AS event_id,
        e.stroke,
        e.distance,
        e.gender AS event_gender,
        e.round,
        e.external_id AS event_external_id,

        m.id AS meet_id,
        m.name AS meet_name,
        m.city AS meet_city,
        m.nation AS meet_nation,
        m.start_date,
        m.end_date,
        m.pool_type,

        s.id AS swimmer_id,
        s.firstname,
        s.lastname,
        s.birthdate,
        s.gender AS swimmer_gender,
        s.external_id AS swimmer_external_id

    FROM results r
    JOIN events e ON r.event_id = e.id
    JOIN meet  m ON e.meet_id = m.id
    JOIN swimmers s ON r.swimmer_id = s.id

    WHERE r.swimmer_id = :swimmerId
    ORDER BY e.distance ASC
""", nativeQuery = true)
    List<Object[]> findFullResults(@Param("swimmerId") Long swimmerId);

    @Query("""
    SELECT rs
    FROM ResultSplit rs
    WHERE rs.result.id = :resultId
    ORDER BY CAST(rs.distance AS integer)
""")
    List<ResultSplit> findSplitsByResultId(@Param("resultId") Long resultId);

}
