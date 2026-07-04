package com.walid.featureflagplatform.controller;

import com.walid.featureflagplatform.dto.FeatureDto;
import com.walid.featureflagplatform.dto.FeatureRequest;
import com.walid.featureflagplatform.service.FeatureService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/features")
@RequiredArgsConstructor
public class FeatureController {

    private final FeatureService featureService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FeatureDto createFeature(@Valid @RequestBody FeatureRequest request) {
        return featureService.createFeature(request);
    }

    @GetMapping
    public List<FeatureDto> getAllFeatures() {
        return featureService.getAllFeatures();
    }

    @GetMapping("/{key}")
    public FeatureDto getFeatureByKey(@PathVariable String key) {
        return featureService.getFeatureByKey(key);
    }

    @GetMapping("/by-domain/{domainId}")
    public List<FeatureDto> getFeaturesByDomain(@PathVariable Long domainId) {
        return featureService.getFeaturesByDomain(domainId);
    }

    @PutMapping("/{key}")
    public FeatureDto updateFeature(@PathVariable String key, @Valid @RequestBody FeatureRequest request) {
        return featureService.updateFeature(key, request);
    }

    @PatchMapping("/{key}/toggle")
    public FeatureDto toggleFeature(@PathVariable String key, @RequestParam boolean enabled) {
        return featureService.toggleFeatureEnabled(key, enabled);
    }

    @DeleteMapping("/{key}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFeature(@PathVariable String key) {
        featureService.deleteFeature(key);
    }
}
