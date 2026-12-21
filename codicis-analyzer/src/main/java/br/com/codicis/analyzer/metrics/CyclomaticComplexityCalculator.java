package br.com.codicis.analyzer.metrics;

import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.stmt.CatchClause;
import com.github.javaparser.ast.stmt.DoStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.ForEachStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.SwitchEntry;
import com.github.javaparser.ast.stmt.WhileStmt;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.ConditionalExpr;

import java.util.Objects;

/**
 * Calculates the cyclomatic complexity of Java methods.
 *
 * <p>Cyclomatic complexity represents the number of independent
 * execution paths through a method.</p>
 *
 * <p>The calculation starts at one and increments for each
 * decision point found in the method body.</p>
 *
 * <p>The following constructs increase complexity:</p>
 * <ul>
 *     <li>if statements</li>
 *     <li>for statements</li>
 *     <li>enhanced for statements</li>
 *     <li>while statements</li>
 *     <li>do-while statements</li>
 *     <li>catch clauses</li>
 *     <li>case labels, excluding default labels</li>
 *     <li>logical AND and OR operators</li>
 *     <li>conditional (ternary) expressions</li>
 * </ul>
 */
public final class CyclomaticComplexityCalculator {

    /**
     * Calculates the cyclomatic complexity of the given method.
     *
     * @param method method whose complexity must be calculated
     * @return calculated cyclomatic complexity
     * @throws NullPointerException if the method is null
     */
    public int calculate(MethodDeclaration method) {

        Objects.requireNonNull(
                method,
                "Method declaration must not be null."
        );

        int complexity = 1;

        if (method.getBody().isEmpty()) {
            return complexity;
        }

        var body = method.getBody().orElseThrow();

        complexity += body.findAll(IfStmt.class).size();
        complexity += body.findAll(ForStmt.class).size();
        complexity += body.findAll(ForEachStmt.class).size();
        complexity += body.findAll(WhileStmt.class).size();
        complexity += body.findAll(DoStmt.class).size();
        complexity += body.findAll(CatchClause.class).size();

        complexity += body.findAll(SwitchEntry.class).stream()
                .filter(entry -> !entry.isDefault())
                .mapToInt(entry -> entry.getLabels().size())
                .sum();

        complexity += body.findAll(BinaryExpr.class).stream()
                .filter(expression ->
                        expression.getOperator() == BinaryExpr.Operator.AND
                                || expression.getOperator() == BinaryExpr.Operator.OR
                )
                .count();

        complexity += body.findAll(ConditionalExpr.class).size();

        return complexity;
    }

}
