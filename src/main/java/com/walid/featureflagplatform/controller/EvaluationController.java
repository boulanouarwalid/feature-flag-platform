package com.walid.featureflagplatform.controller;

import com.walid.featureflagplatform.dto.EvaluateResponse;
import com.walid.featureflagplatform.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/evaluate")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    @GetMapping("/{featureKey}")
    public EvaluateResponse evaluate(
            @PathVariable String featureKey,
            @RequestParam String userId,
            @RequestParam(required = false) String environment) {
        return evaluationService.evaluate(featureKey, userId, environment);
    }
}
