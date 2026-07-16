package dio.budgeting.application.input;

import dio.budgeting.domain.Category;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Teste unitário "puro": não sobe o contexto do Spring nem depende de
 * OPENAI_API_KEY, pois valida diretamente as constraints de Bean Validation
 * declaradas em {@link PersistTransactionInput}. Pode ser executado
 * normalmente com `./gradlew test`, mesmo sem créditos/chave de IA.
 */
class PersistTransactionInputTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void deveAceitarUmaTransacaoValida() {
        var input = new PersistTransactionInput("Compra no mercado", 5000L, Category.GROCERIES);

        Set<ConstraintViolation<PersistTransactionInput>> violations = validator.validate(input);

        assertTrue(violations.isEmpty());
    }

    @Test
    void deveRejeitarDescricaoEmBranco() {
        var input = new PersistTransactionInput("   ", 5000L, Category.GROCERIES);

        Set<ConstraintViolation<PersistTransactionInput>> violations = validator.validate(input);

        assertEquals(1, violations.size());
        assertEquals("description", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void deveRejeitarValorZeroOuNegativo() {
        var input = new PersistTransactionInput("Compra no mercado", 0L, Category.GROCERIES);

        Set<ConstraintViolation<PersistTransactionInput>> violations = validator.validate(input);

        assertEquals(1, violations.size());
        assertEquals("amount", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void deveRejeitarCategoriaNula() {
        var input = new PersistTransactionInput("Compra no mercado", 5000L, null);

        Set<ConstraintViolation<PersistTransactionInput>> violations = validator.validate(input);

        assertEquals(1, violations.size());
        assertEquals("category", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void deveRejeitarDescricaoMuitoLonga() {
        var input = new PersistTransactionInput("a".repeat(256), 5000L, Category.GROCERIES);

        Set<ConstraintViolation<PersistTransactionInput>> violations = validator.validate(input);

        assertEquals(1, violations.size());
        assertEquals("description", violations.iterator().next().getPropertyPath().toString());
    }
}
