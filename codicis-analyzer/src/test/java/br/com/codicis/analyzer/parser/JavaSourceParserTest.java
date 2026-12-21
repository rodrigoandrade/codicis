
package br.com.codicis.analyzer.parser;

import com.github.javaparser.ast.CompilationUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JavaSourceParserTest {

    private JavaSourceParser parser;

    @BeforeEach
    void setUp() {
        parser = new JavaSourceParser();
    }

    @Test
    void shouldParseValidJavaSource() {
        String sourceCode = """
                public class Customer {
                    private String name;
                }
                """;

        CompilationUnit result = parser.parse(sourceCode);

        assertNotNull(result);
        assertEquals("Customer", result.getClassByName("Customer")
                .orElseThrow().getNameAsString());
    }

    @Test
    void shouldParseEmptyClass() {
        String sourceCode = """
                public class Customer {
                }
                """;

        CompilationUnit result = parser.parse(sourceCode);

        assertNotNull(result);
        assertTrue(result.getClassByName("Customer").isPresent());
    }

    @Test
    void shouldParseClassWithMethods() {
        String sourceCode = """
                public class CustomerService {

                    public void createCustomer() {
                        System.out.println("Created");
                    }

                    public String getCustomerName() {
                        return "Customer";
                    }
                }
                """;

        CompilationUnit result = parser.parse(sourceCode);

        assertEquals(2, result.findAll(
                com.github.javaparser.ast.body.MethodDeclaration.class
        ).size());
    }

    @Test
    void shouldParseImports() {
        String sourceCode = """
                import java.util.List;
                import java.util.ArrayList;

                public class CustomerService {
                    private List<String> customers = new ArrayList<>();
                }
                """;

        CompilationUnit result = parser.parse(sourceCode);

        assertEquals(2, result.getImports().size());
    }

    @Test
    void shouldThrowExceptionWhenSourceCodeIsInvalid() {
        String sourceCode = """
                public class Customer {
                    public void createCustomer( {
                }
                """;

        assertThrows(
                JavaSourceParserException.class,
                () -> parser.parse(sourceCode)
        );
    }

    @Test
    void shouldThrowExceptionWhenSourceCodeIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(null)
        );
    }

    @Test
    void shouldThrowExceptionWhenSourceCodeIsBlank() {
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("   ")
        );
    }
}
