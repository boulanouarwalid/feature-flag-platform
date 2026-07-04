package com.walid.featureflagplatform;

import com.walid.featureflagplatform.dto.AuditDto;
import com.walid.featureflagplatform.dto.DashboardSummary;
import com.walid.featureflagplatform.dto.DomainDto;
import com.walid.featureflagplatform.dto.DomainRequest;
import com.walid.featureflagplatform.dto.EvaluateResponse;
import com.walid.featureflagplatform.dto.FeatureDto;
import com.walid.featureflagplatform.dto.FeatureRequest;
import com.walid.featureflagplatform.dto.StrategyDto;
import com.walid.featureflagplatform.dto.StrategyRequest;
import com.walid.featureflagplatform.exception.*;
import com.walid.featureflagplatform.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class FeatureFlagIntegrationTest {

    @Autowired
    private DomainService domainService;

    @Autowired
    private FeatureService featureService;

    @Autowired
    private StrategyService strategyService;

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private AuditService auditService;

    @Autowired
    private DashboardService dashboardService;

    private Long domainId;

    @BeforeEach
    void setUp() {
        DomainRequest domainReq = new DomainRequest();
        domainReq.setName("test-domain");
        domainReq.setDescription("Test domain");
        DomainDto domain = domainService.createDomain(domainReq);
        domainId = domain.getId();
    }

    @Test
    void createDomainAndGetIt() {
        DomainDto found = domainService.getDomain(domainId);
        assertEquals("test-domain", found.getName());
    }

    @Test
    void duplicateDomainThrows409() {
        DomainRequest dup = new DomainRequest();
        dup.setName("test-domain");
        assertThrows(DuplicateDomainException.class, () -> domainService.createDomain(dup));
    }

    @Test
    void domainNotFoundThrows404() {
        assertThrows(DomainNotFoundException.class, () -> domainService.getDomain(999L));
    }

    @Test
    void createFeatureAndEvaluateWithPercentageStrategy() {
        FeatureRequest featReq = new FeatureRequest();
        featReq.setKey("feature-1");
        featReq.setDescription("desc");
        featReq.setDomainId(domainId);
        featReq.setDescription("First feature");
        FeatureDto feature = featureService.createFeature(featReq);
        assertEquals("feature-1", feature.getKey());
        assertFalse(feature.isEnabled());

        featureService.toggleFeatureEnabled("feature-1", true);

        StrategyRequest stratReq = new StrategyRequest();
        stratReq.setType("PERCENTAGE");
        stratReq.setConfig("{\"percentage\": 100}");
        strategyService.addStrategy("feature-1", stratReq);

        EvaluateResponse result = evaluationService.evaluate("feature-1", "user1", "PROD");
        assertTrue(result.isEnabled());
        assertEquals("feature-1", result.getKey());
        assertEquals("user1", result.getUserId());
        assertEquals("PROD", result.getEnvironment());
    }

    @Test
    void featureDisabledReturnsFalse() {
        FeatureRequest featReq = new FeatureRequest();
        featReq.setKey("feature-off");
        featReq.setDescription("desc");
        featReq.setDomainId(domainId);
        featureService.createFeature(featReq);

        StrategyRequest stratReq = new StrategyRequest();
        stratReq.setType("PERCENTAGE");
        stratReq.setConfig("{\"percentage\": 100}");
        strategyService.addStrategy("feature-off", stratReq);

        EvaluateResponse result = evaluationService.evaluate("feature-off", "user1", "PROD");
        assertFalse(result.isEnabled());
    }

    @Test
    void userNotInAllowlistReturnsFalse() {
        FeatureRequest featReq = new FeatureRequest();
        featReq.setKey("feature-allow");
        featReq.setDescription("desc");
        featReq.setDomainId(domainId);
        featureService.createFeature(featReq);
        featureService.toggleFeatureEnabled("feature-allow", true);

        StrategyRequest stratReq = new StrategyRequest();
        stratReq.setType("ALLOWLIST");
        stratReq.setConfig("{\"userIds\": [\"alice\", \"bob\"]}");
        strategyService.addStrategy("feature-allow", stratReq);

        assertFalse(evaluationService.evaluate("feature-allow", "charlie", "PROD").isEnabled());
        assertTrue(evaluationService.evaluate("feature-allow", "alice", "PROD").isEnabled());
    }

    @Test
    void environmentStrategyFiltersCorrectly() {
        FeatureRequest featReq = new FeatureRequest();
        featReq.setKey("feature-env");
        featReq.setDescription("desc");
        featReq.setDomainId(domainId);
        featureService.createFeature(featReq);
        featureService.toggleFeatureEnabled("feature-env", true);

        StrategyRequest stratReq = new StrategyRequest();
        stratReq.setType("ENVIRONMENT");
        stratReq.setConfig("{\"environments\": [\"PROD\"]}");
        strategyService.addStrategy("feature-env", stratReq);

        assertTrue(evaluationService.evaluate("feature-env", "user1", "PROD").isEnabled());
        assertFalse(evaluationService.evaluate("feature-env", "user1", "DEV").isEnabled());
    }

    @Test
    void auditEntriesAreCreated() {
        DomainRequest domainReq = new DomainRequest();
        domainReq.setName("audit-domain");
        domainService.createDomain(domainReq);

        Page<AuditDto> entries = auditService.getAuditEntries(null, 0, 100);
        assertTrue(entries.getTotalElements() >= 2);
    }

    @Test
    void auditFilteredByEntityType() {
        Page<AuditDto> domainLogs = auditService.getAuditEntries("DOMAIN", 0, 100);
        assertTrue(domainLogs.getTotalElements() >= 1);
        assertTrue(domainLogs.getContent().stream().allMatch(a -> a.getEntityType().equals("DOMAIN")));
    }

    @Test
    void dashboardReflectsData() {
        FeatureRequest f1 = new FeatureRequest();
        f1.setKey("dashboard-f1");
        f1.setDescription("desc");
        f1.setDomainId(domainId);
        featureService.createFeature(f1);

        FeatureRequest f2 = new FeatureRequest();
        f2.setKey("dashboard-f2");
        f2.setDescription("desc");
        f2.setDomainId(domainId);
        featureService.createFeature(f2);

        featureService.toggleFeatureEnabled("dashboard-f1", true);

        StrategyRequest s1 = new StrategyRequest();
        s1.setType("PERCENTAGE");
        s1.setConfig("{\"percentage\": 50}");
        strategyService.addStrategy("dashboard-f1", s1);

        StrategyRequest s2 = new StrategyRequest();
        s2.setType("ALLOWLIST");
        s2.setConfig("{\"userIds\": [\"u1\"]}");
        strategyService.addStrategy("dashboard-f2", s2);

        DashboardSummary summary = dashboardService.getSummary();

        assertEquals(1, summary.getTotalDomains());
        assertEquals(2, summary.getTotalFeatures());
        assertEquals(1, summary.getEnabledFeatures());
        assertEquals(1, summary.getDisabledFeatures());
        assertTrue(summary.getStrategiesByType().containsKey("PERCENTAGE"));
        assertTrue(summary.getStrategiesByType().containsKey("ALLOWLIST"));
    }

    @Test
    void duplicateFeatureThrows409() {
        FeatureRequest featReq = new FeatureRequest();
        featReq.setKey("dup-feature");
        featReq.setDescription("desc");
        featReq.setDomainId(domainId);
        featureService.createFeature(featReq);

        assertThrows(DuplicateFeatureException.class, () -> featureService.createFeature(featReq));
    }

    @Test
    void featureNotFoundThrows404() {
        assertThrows(FeatureNotFoundException.class,
                () -> featureService.getFeatureByKey("nonexistent"));
    }

    @Test
    void strategyNotFoundThrows404() {
        assertThrows(StrategyNotFoundException.class,
                () -> strategyService.deleteStrategy(999L));
    }

    @Test
    void invalidStrategyTypeThrows400() {
        FeatureRequest featReq = new FeatureRequest();
        featReq.setKey("bad-strategy");
        featReq.setDescription("desc");
        featReq.setDomainId(domainId);
        featureService.createFeature(featReq);

        StrategyRequest stratReq = new StrategyRequest();
        stratReq.setType("INVALID_TYPE");
        stratReq.setConfig("{}");
        assertThrows(InvalidStrategyTypeException.class,
                () -> strategyService.addStrategy("bad-strategy", stratReq));
    }

    @Test
    void toggleFeatureEnabledFlipsMasterSwitch() {
        FeatureRequest featReq = new FeatureRequest();
        featReq.setKey("toggle-test");
        featReq.setDescription("desc");
        featReq.setDomainId(domainId);
        featureService.createFeature(featReq);

        assertFalse(evaluationService.evaluate("toggle-test", "u1", "P").isEnabled());

        featureService.toggleFeatureEnabled("toggle-test", true);

        assertTrue(evaluationService.evaluate("toggle-test", "u1", "P").isEnabled());
    }

    @Test
    void deleteStrategyChangesEvaluation() {
        FeatureRequest featReq = new FeatureRequest();
        featReq.setKey("del-strat");
        featReq.setDescription("desc");
        featReq.setDomainId(domainId);
        featureService.createFeature(featReq);
        featureService.toggleFeatureEnabled("del-strat", true);

        StrategyRequest s = new StrategyRequest();
        s.setType("ALLOWLIST");
        s.setConfig("{\"userIds\": [\"admin\"]}");
        StrategyDto added = strategyService.addStrategy("del-strat", s);

        assertFalse(evaluationService.evaluate("del-strat", "user1", "P").isEnabled());

        strategyService.deleteStrategy(added.getId());

        assertTrue(evaluationService.evaluate("del-strat", "user1", "P").isEnabled());
    }
}
