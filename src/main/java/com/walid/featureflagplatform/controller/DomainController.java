package com.walid.featureflagplatform.controller;

import com.walid.featureflagplatform.dto.DomainDto;
import com.walid.featureflagplatform.dto.DomainRequest;
import com.walid.featureflagplatform.service.DomainService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/domains")
@RequiredArgsConstructor
public class DomainController {

    private final DomainService domainService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DomainDto createDomain(@Valid @RequestBody DomainRequest request) {
        return domainService.createDomain(request);
    }

    @GetMapping
    public List<DomainDto> getAllDomains() {
        return domainService.getAllDomains();
    }

    @GetMapping("/{id}")
    public DomainDto getDomain(@PathVariable Long id) {
        return domainService.getDomain(id);
    }

    @GetMapping("/by-name/{name}")
    public DomainDto getDomainByName(@PathVariable String name) {
        return domainService.getDomainByName(name);
    }

    @PutMapping("/{id}")
    public DomainDto updateDomain(@PathVariable Long id, @Valid @RequestBody DomainRequest request) {
        return domainService.updateDomain(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDomain(@PathVariable Long id) {
        domainService.deleteDomain(id);
    }
}
