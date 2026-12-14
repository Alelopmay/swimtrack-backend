package com.alejandroLopez.Controller;

import com.alejandroLopez.model.Result;
import com.alejandroLopez.model.ResultSplit;
import com.alejandroLopez.service.ResultService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/results")
@CrossOrigin(origins = "*")
public class ResultController {

    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    // ----------------------------------------------------------
    // 1) Buscar resultado por ID interno
    // ----------------------------------------------------------
    @GetMapping("/{resultId}")
    public ResponseEntity<?> getResultById(@PathVariable Long resultId) {
        return resultService.getById(resultId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ----------------------------------------------------------
    // 2) Buscar resultados del nadador (versión HQL)
    // ----------------------------------------------------------
    @GetMapping("/swimmer/{swimmerId}")
    public ResponseEntity<?> getResultsBySwimmer(@PathVariable Long swimmerId) {
        List<Result> list = resultService.getResultsBySwimmer(swimmerId);
        return ResponseEntity.ok(list);
    }

    // ----------------------------------------------------------
    // 3) Versión FULL (JOIN nativo con Meet + Event + Swimmer)
    // ----------------------------------------------------------
    @GetMapping("/full/{swimmerId}")
    public ResponseEntity<?> getFullResults(@PathVariable Long swimmerId) {
        List<Map<String, Object>> list = resultService.getFullResults(swimmerId);
        return ResponseEntity.ok(list);
    }
    @GetMapping("/{resultId}/splits")
    public ResponseEntity<List<ResultSplit>> getSplits(
            @PathVariable Long resultId
    ) {
        List<ResultSplit> splits = resultService.getSplitsByResultId(resultId);
        return ResponseEntity.ok(splits);
    }
}
