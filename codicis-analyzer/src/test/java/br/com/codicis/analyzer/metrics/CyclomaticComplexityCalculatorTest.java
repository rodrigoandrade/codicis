package br.com.codicis.analyzer.metrics;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.body.MethodDeclaration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CyclomaticComplexityCalculatorTest {

    private CyclomaticComplexityCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new CyclomaticComplexityCalculator();
    }

    @Test
    void shouldReturnOneForSimpleMethod() {
        MethodDeclaration method = parseMethod("""
                public void execute() {
                    System.out.println("Hello");
                }
                """);

        assertEquals(1, calculator.calculate(method));
    }

    @Test
    void shouldIncrementComplexityForIfStatement() {
        MethodDeclaration method = parseMethod("""
                public void execute(boolean condition) {
                    if (condition) {
                        System.out.println("True");
                    }
                }
                """);

        assertEquals(2, calculator.calculate(method));
    }

    @Test
    void shouldIncrementComplexityForIfElseIfStatements() {
        MethodDeclaration method = parseMethod("""
                public void execute(int value) {
                    if (value > 10) {
                        System.out.println("High");
                    } else if (value > 5) {
                        System.out.println("Medium");
                    } else {
                        System.out.println("Low");
                    }
                }
                """);

        assertEquals(3, calculator.calculate(method));
    }

    @Test
    void shouldIncrementComplexityForForAndWhileStatements() {
        MethodDeclaration method = parseMethod("""
                public void execute(int limit) {
                    for (int i = 0; i < limit; i++) {
                        while (i > 0) {
                            i--;
                        }
                    }
                }
                """);

        assertEquals(3, calculator.calculate(method));
    }

    @Test
    void shouldIncrementComplexityForEnhancedForStatement() {
        MethodDeclaration method = parseMethod("""
                public void execute(java.util.List<String> values) {
                    for (String value : values) {
                        System.out.println(value);
                    }
                }
                """);

        assertEquals(2, calculator.calculate(method));
    }

    @Test
    void shouldIncrementComplexityForDoWhileStatement() {
        MethodDeclaration method = parseMethod("""
                public void execute(boolean condition) {
                    do {
                        System.out.println("Running");
                    } while (condition);
                }
                """);

        assertEquals(2, calculator.calculate(method));
    }

    @Test
    void shouldIncrementComplexityForCatchClause() {
        MethodDeclaration method = parseMethod("""
                public void execute() {
                    try {
                        System.out.println("Running");
                    } catch (RuntimeException exception) {
                        System.out.println("Error");
                    }
                }
                """);

        assertEquals(2, calculator.calculate(method));
    }

    @Test
    void shouldIncrementComplexityForLogicalAndOperator() {
        MethodDeclaration method = parseMethod("""
                public void execute(boolean first, boolean second) {
                    if (first && second) {
                        System.out.println("True");
                    }
                }
                """);

        assertEquals(3, calculator.calculate(method));
    }

    @Test
    void shouldIncrementComplexityForLogicalOrOperator() {
        MethodDeclaration method = parseMethod("""
                public void execute(boolean first, boolean second) {
                    if (first || second) {
                        System.out.println("True");
                    }
                }
                """);

        assertEquals(3, calculator.calculate(method));
    }

    @Test
    void shouldIncrementComplexityForMultipleLogicalOperators() {
        MethodDeclaration method = parseMethod("""
                public void execute(
                        boolean first,
                        boolean second,
                        boolean third
                ) {
                    if (first && second || third) {
                        System.out.println("True");
                    }
                }
                """);

        assertEquals(4, calculator.calculate(method));
    }

    @Test
    void shouldIncrementComplexityForTernaryExpression() {
        MethodDeclaration method = parseMethod("""
                public String execute(boolean condition) {
                    return condition ? "YES" : "NO";
                }
                """);

        assertEquals(2, calculator.calculate(method));
    }

    @Test
    void shouldIncrementComplexityForSwitchCases() {
        MethodDeclaration method = parseMethod("""
                public void execute(int value) {
                    switch (value) {
                        case 1:
                            System.out.println("One");
                            break;
                        case 2:
                            System.out.println("Two");
                            break;
                        case 3:
                            System.out.println("Three");
                            break;
                        default:
                            System.out.println("Other");
                    }
                }
                """);

        assertEquals(4, calculator.calculate(method));
    }

    @Test
    void shouldIncrementComplexityForNestedStructures() {
        MethodDeclaration method = parseMethod("""
                public void execute(
                        boolean condition,
                        int limit
                ) {
                    if (condition) {
                        for (int i = 0; i < limit; i++) {
                            while (i > 0) {
                                i--;
                            }
                        }
                    }
                }
                """);

        assertEquals(4, calculator.calculate(method));
    }

    @Test
    void shouldReturnOneForMethodWithoutBody() {
        MethodDeclaration method = parseMethod("""
                public abstract void execute();
                """);

        assertEquals(1, calculator.calculate(method));
    }

    @Test
    void shouldRejectNullMethod() {
        assertThrows(
                NullPointerException.class,
                () -> calculator.calculate(null)
        );
    }

    private MethodDeclaration parseMethod(String sourceCode) {
        return StaticJavaParser
                .parseMethodDeclaration(sourceCode);
    }

}
