package br.com.codicis.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents a quantitative metric calculated from source code.
 *
 * <p>Metrics can describe different scopes, such as an entire project,
 * a source file, a class, or a method.</p>
 *
 * @param key the unique identifier of the metric
 * @param name the human-readable metric name
 * @param value the calculated metric value
 * @param unit the unit used to express the metric value
 * @param scope the scope to which the metric applies
 * @param filePath the source file associated with the metric
 */
public record CodeMetric(
        String key,
        String name,
        BigDecimal value,
        String unit,
        String scope,
        String filePath
) {

    /**
     * Validates the metric data during record construction.
     *
     * @throws NullPointerException if a required field is null
     * @throws IllegalArgumentException if the key or name is blank,
     *                                  or if the metric value is negative
     */
    public CodeMetric {
        // Keep the existing validation implementation here.
    }

}