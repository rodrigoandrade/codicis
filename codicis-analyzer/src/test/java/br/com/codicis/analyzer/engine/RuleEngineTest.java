package br.com.codicis.analyzer.engine;

import br.com.codicis.analyzer.rule.AnalysisRule;
import br.com.codicis.domain.enums.IssueType;
import br.com.codicis.domain.enums.Severity;
import br.com.codicis.domain.model.AnalysisIssue;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RuleEngineTest {

    private CompilationUnit compilationUnit;

    @BeforeEach
    void setUp() {
        compilationUnit = StaticJavaParser.parse("""
                public class Customer {
                    public void createCustomer() {
                        System.out.println("Created");
                    }
                }
                """);
    }

    @Test
    void shouldExecuteSingleRule() {
        AnalysisRule rule = createRule("JAVA001", "Test Rule", List.of());

        RuleEngine engine = new RuleEngine(List.of(rule));

        List<AnalysisIssue> result = engine.execute(compilationUnit);

        assertTrue(result.isEmpty());
        assertEquals(1, engine.getRuleCount());
    }

    @Test
    void shouldExecuteMultipleRules() {
        AnalysisRule firstRule = createRule("JAVA001", "First Rule", List.of());
        AnalysisRule secondRule = createRule("JAVA002", "Second Rule", List.of());

        RuleEngine engine = new RuleEngine(List.of(firstRule, secondRule));

        List<AnalysisIssue> result = engine.execute(compilationUnit);

        assertTrue(result.isEmpty());
        assertEquals(2, engine.getRuleCount());
    }

    @Test
    void shouldConsolidateIssuesFromMultipleRules() {
        AnalysisIssue firstIssue = createIssue("JAVA001");
        AnalysisIssue secondIssue = createIssue("JAVA002");

        AnalysisRule firstRule = createRule(
                "JAVA001", "First Rule", List.of(firstIssue)
        );

        AnalysisRule secondRule = createRule(
                "JAVA002", "Second Rule", List.of(secondIssue)
        );

        RuleEngine engine = new RuleEngine(List.of(firstRule, secondRule));

        List<AnalysisIssue> result = engine.execute(compilationUnit);

        assertEquals(2, result.size());
        assertTrue(result.contains(firstIssue));
        assertTrue(result.contains(secondIssue));
    }

    @Test
    void shouldReturnEmptyListWhenNoRulesAreRegistered() {
        RuleEngine engine = new RuleEngine(List.of());

        List<AnalysisIssue> result = engine.execute(compilationUnit);

        assertTrue(result.isEmpty());
        assertEquals(0, engine.getRuleCount());
    }

    @Test
    void shouldPreserveRuleExecutionOrder() {
        List<String> executionOrder = new ArrayList<>();

        AnalysisRule firstRule = createTrackingRule(
                "JAVA001", executionOrder
        );

        AnalysisRule secondRule = createTrackingRule(
                "JAVA002", executionOrder
        );

        AnalysisRule thirdRule = createTrackingRule(
                "JAVA003", executionOrder
        );

        RuleEngine engine = new RuleEngine(
                List.of(firstRule, secondRule, thirdRule)
        );

        engine.execute(compilationUnit);

        assertEquals(
                List.of("JAVA001", "JAVA002", "JAVA003"),
                executionOrder
        );
    }

    @Test
    void shouldRejectNullRulesCollection() {
        assertThrows(
                NullPointerException.class,
                () -> new RuleEngine(null)
        );
    }

    @Test
    void shouldRejectNullRule() {
        List<AnalysisRule> rules = new ArrayList<>();
        rules.add(createRule("JAVA001", "Valid Rule", List.of()));
        rules.add(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> new RuleEngine(rules)
        );
    }

    @Test
    void shouldRejectNullCompilationUnit() {
        RuleEngine engine = new RuleEngine(List.of());

        assertThrows(
                NullPointerException.class,
                () -> engine.execute(null)
        );
    }

    @Test
    void shouldRejectRuleReturningNull() {
        AnalysisRule rule = createRuleReturningNull();

        RuleEngine engine = new RuleEngine(List.of(rule));

        assertThrows(
                NullPointerException.class,
                () -> engine.execute(compilationUnit)
        );
    }

    @Test
    void shouldReturnImmutableResult() {
        AnalysisIssue issue = createIssue("JAVA001");

        AnalysisRule rule = createRule(
                "JAVA001", "Test Rule", List.of(issue)
        );

        RuleEngine engine = new RuleEngine(List.of(rule));

        List<AnalysisIssue> result = engine.execute(compilationUnit);

        assertThrows(
                UnsupportedOperationException.class,
                () -> result.add(createIssue("JAVA002"))
        );
    }

    private AnalysisRule createRule(
            String key,
            String name,
            List<AnalysisIssue> issues
    ) {
        return new AnalysisRule() {

            @Override
            public String getKey() {
                return key;
            }

            @Override
            public String getName() {
                return name;
            }

            @Override
            public List<AnalysisIssue> analyze(
                    CompilationUnit compilationUnit
            ) {
                return issues;
            }
        };
    }

    private AnalysisRule createTrackingRule(
            String key,
            List<String> executionOrder
    ) {
        return new AnalysisRule() {

            @Override
            public String getKey() {
                return key;
            }

            @Override
            public String getName() {
                return "Tracking Rule";
            }

            @Override
            public List<AnalysisIssue> analyze(
                    CompilationUnit compilationUnit
            ) {
                executionOrder.add(key);
                return List.of();
            }
        };
    }

    private AnalysisRule createRuleReturningNull() {
        return new AnalysisRule() {

            @Override
            public String getKey() {
                return "JAVA_NULL";

            }

            @Override
            public String getName() {
                return "Invalid Rule";
            }

            @Override
            public List<AnalysisIssue> analyze(
                    CompilationUnit compilationUnit
            ) {
                return null;
            }
        };
    }

    private AnalysisIssue createIssue(String ruleKey) {
        return new AnalysisIssue(
                UUID.randomUUID(),
                ruleKey,
                "Test issue detected.",
                "Customer.java",
                2,
                2,
                IssueType.CODE_SMELL,
                Severity.MAJOR
        );
    }
}
