package com.walid.featureflagplatform.controller;

import com.walid.featureflagplatform.dto.StrategyDto;
import com.walid.featureflagplatform.dto.StrategyRequest;
import com.walid.featureflagplatform.service.StrategyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/features/{featureKey}/strategies")
@RequiredArgsConstructor
public class StrategyController {

    private final StrategyService strategyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StrategyDto addStrategy(@PathVariable String featureKey, @Valid @RequestBody StrategyRequest request) {
        return strategyService.addStrategy(featureKey, request);
    }

    @GetMapping
    public List<StrategyDto> getStrategies(@PathVariable String featureKey) {
        return strategyService.getStrategiesForFeature(featureKey);
    }

    @DeleteMapping("/{strategyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStrategy(@PathVariable String featureKey, @PathVariable Long strategyId) {
        strategyService.deleteStrategy(strategyId);
    }
}
