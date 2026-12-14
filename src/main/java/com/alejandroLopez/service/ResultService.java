package com.alejandroLopez.service;

import com.alejandroLopez.model.Result;
import com.alejandroLopez.model.ResultSplit;
import com.alejandroLopez.repository.ResultRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ResultService {

    private final ResultRepository resultRepo;

    public ResultService(ResultRepository resultRepo) {
        this.resultRepo = resultRepo;
    }

    // ----------------------------------------------------------
    // 1) Buscar un resultado por ID interno (pk)
    // ----------------------------------------------------------
    public Optional<Result> getById(Long id) {
        return resultRepo.findById(id);
    }

    // ----------------------------------------------------------
    // 2) Buscar todos los resultados de un nadador (consulta HQL)
    // ----------------------------------------------------------
    public List<Result> getResultsBySwimmer(Long swimmerId) {
        return resultRepo.findResultsBySwimmerId(swimmerId);
    }

    // ----------------------------------------------------------
    // 3) Consulta FULL (JOIN nativo)
    // ----------------------------------------------------------
    public List<Map<String, Object>> getFullResults(Long swimmerId) {

        List<Object[]> rows = resultRepo.findFullResults(swimmerId);
        List<Map<String, Object>> list = new ArrayList<>();

        for (Object[] r : rows) {

            Map<String, Object> m = new HashMap<>();
            int i = 0;

            m.put("resultId", r[i++]);
            m.put("time", r[i++]);
            m.put("heat", r[i++]);
            m.put("lane", r[i++]);
            m.put("rank", r[i++]);
            m.put("dsq", r[i++]);
            m.put("resultExternalId", r[i++]);

            m.put("eventId", r[i++]);
            m.put("stroke", r[i++]);
            m.put("distance", r[i++]);
            m.put("eventGender", r[i++]);
            m.put("round", r[i++]);
            m.put("eventExternalId", r[i++]);

            m.put("meetId", r[i++]);
            m.put("meetName", r[i++]);
            m.put("meetCity", r[i++]);
            m.put("meetNation", r[i++]);

            // ⭐ IMPORTANTE: ORDEN EXACTO DEL SELECT EN LA QUERY
            m.put("startDate", r[i++]);   // m.start_date
            m.put("endDate", r[i++]);     // m.end_date  ← FALTABA!
            m.put("poolType", r[i++]);    // m.pool_type

            m.put("swimmerId", r[i++]);         // s.id
            m.put("firstname", r[i++]);         // s.firstname
            m.put("lastname", r[i++]);          // s.lastname
            m.put("birthdate", r[i++]);         // s.birthdate
            m.put("swimmerGender", r[i++]);     // s.gender
            m.put("swimmerExternalId", r[i++]); // s.external_id

            list.add(m);
        }
        return list;
    }

    public List<ResultSplit> getSplitsByResultId(Long resultId) {

        if (resultId == null) {
            throw new IllegalArgumentException("resultId no puede ser null");
        }

        // ✅ Validar que el result existe
        resultRepo.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Result no encontrado"));

        return resultRepo.findSplitsByResultId(resultId);
    }
}
