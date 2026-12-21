package br.com.codicis.analyzer.rule;

import br.com.codicis.analyzer.metrics.CyclomaticComplexityCalculator;
import br.com.codicis.domain.enums.IssueType;
import br.com.codicis.domain.enums.Severity;
import br.com.codicis.domain.model.AnalysisIssue;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MethodComplexityRuleTest {

    private CyclomaticComplexityCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new CyclomaticComplexityCalculator();
    }

    @Test
    void shouldReturnRuleKey() {
        MethodComplexityRule rule = createRule(10);

        assertEquals("JAVA001", rule.getKey());
    }

    @Test
    void shouldReturnRuleName() {
        MethodComplexityRule rule = createRule(10);

        assertEquals(
                "Methods should not have excessive cyclomatic complexity",
                rule.getName()
        );
    }

    @Test
    void shouldReturnEmptyListWhenMethodComplexityIsBelowThreshold() {
        CompilationUnit compilationUnit = parseSource("""
                public class OrderService {
                    public void processOrder() {
                        System.out.println("Processing");
                    }
                }
                """);

        MethodComplexityRule rule = createRule(10);

        List<AnalysisIssue> issues = rule.analyze(compilationUnit);

        assertTrue(issues.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenMethodComplexityEqualsThreshold() {
        CompilationUnit compilationUnit = parseSource("""
                public class OrderService {
                    public void processOrder(boolean first, boolean second) {
                        if (first) {
                            System.out.println("First");
                        }
                        if (second) {
                            System.out.println("Second");
                        }
                    }
                }
                """);

        MethodComplexityRule rule = createRule(3);

        List<AnalysisIssue> issues = rule.analyze(compilationUnit);

        assertTrue(issues.isEmpty());
    }

    @Test
    void shouldGenerateIssueWhenMethodComplexityExceedsThreshold() {
        CompilationUnit compilationUnit = parseSource("""
                public class OrderService {
                    public void processOrder(int value) {
                        if (value > 10) {
                            System.out.println("High");
                        }
                        if (value > 5) {
                            System.out.println("Medium");
                        }
                        if (value > 1) {
                            System.out.println("Low");
                        }
                    }
                }
                """);

        MethodComplexityRule rule = createRule(3);

        List<AnalysisIssue> issues = rule.analyze(compilationUnit);

        assertEquals(1, issues.size());

        AnalysisIssue issue = issues.getFirst();

        assertEquals("JAVA001", issue.ruleKey());
        assertEquals(IssueType.CODE_SMELL, issue.issueType());
        assertEquals(Severity.MAJOR, issue.severity());
        assertTrue(issue.message().contains("processOrder"));
        assertTrue(issue.message().contains("complexity of 4"));
        assertTrue(issue.message().contains("maximum allowed complexity is 3"));
    }

    @Test
    void shouldDetectMultipleComplexMethods() {
        CompilationUnit compilationUnit = parseSource("""
                public class OrderService {

                    public void processOrder(int value) {
                        if (value > 10) {}
                        if (value > 5) {}
                        if (value > 1) {}
                    }

                    public void validateOrder(int value) {
                        if (value > 10) {}
                        if (value > 5) {}
                        if (value > 1) {}
                        if (value > 0) {}
                    }

                    public void simpleMethod() {
                        System.out.println("Simple");
                    }
                }
                """);

        MethodComplexityRule rule = createRule(3);

        List<AnalysisIssue> issues = rule.analyze(compilationUnit);

        assertEquals(2, issues.size());

        assertTrue(
                issues.stream().anyMatch(
                        issue -> issue.message().contains("processOrder")
                )
        );

        assertTrue(
                issues.stream().anyMatch(
                        issue -> issue.message().contains("validateOrder")
                )
        );
    }

    @Test
    void shouldReturnEmptyListWhenClassHasNoMethods() {
        CompilationUnit compilationUnit = parseSource("""
                public class OrderService {
                    private String name;
                }
                """);

        MethodComplexityRule rule = createRule(10);

        List<AnalysisIssue> issues = rule.analyze(compilationUnit);

        assertTrue(issues.isEmpty());
    }

    @Test
    void shouldReturnIssueWithValidLineNumbers() {
        CompilationUnit compilationUnit = parseSource("""
                public class OrderService {
                    public void processOrder(int value) {
                        if (value > 10) {}
                        if (value > 5) {}
                        if (value > 1) {}
                    }
                }
                """);

        MethodComplexityRule rule = createRule(3);

        List<AnalysisIssue> issues = rule.analyze(compilationUnit);

        assertEquals(1, issues.size());

        AnalysisIssue issue = issues.getFirst();

        assertTrue(issue.startLine() > 0);
        assertTrue(issue.endLine() >= issue.startLine());
    }

    @Test
    void shouldRejectNullCompilationUnit() {
        MethodComplexityRule rule = createRule(10);

        assertThrows(
                NullPointerException.class,
                () -> rule.analyze(null)
        );
    }

    @Test
    void shouldRejectNullCalculator() {
        assertThrows(
                NullPointerException.class,
                () -> new MethodComplexityRule(null, 10)
        );
    }

    @Test
    void shouldRejectZeroMaximumComplexity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> createRule(0)
        );
    }

    @Test
    void shouldRejectNegativeMaximumComplexity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> createRule(-1)
        );
    }

    @Test
    void shouldReturnImmutableIssueList() {
        CompilationUnit compilationUnit = parseSource("""
                public class OrderService {
                    public void processOrder(int value) {
                        if (value > 10) {}
                        if (value > 5) {}
                        if (value > 1) {}
                    }
                }
                """);

        MethodComplexityRule rule = createRule(3);

        List<AnalysisIssue> issues = rule.analyze(compilationUnit);

        assertEquals(1, issues.size());

        assertThrows(
                UnsupportedOperationException.class,
                () -> issues.add(issues.getFirst())
        );
    }

    private MethodComplexityRule createRule(int maximumComplexity) {
        return new MethodComplexityRule(
                calculator,
                maximumComplexity
        );
    }

    private CompilationUnit parseSource(String sourceCode) {
        return StaticJavaParser.parse(sourceCode);
    }

}
