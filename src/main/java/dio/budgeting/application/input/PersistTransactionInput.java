package dio.budgeting.application.input;

import dio.budgeting.domain.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.ai.tool.annotation.ToolParam;

public record PersistTransactionInput(
        @NotBlank(message = "A descrição da transação é obrigatória")
        @Size(max = 255, message = "A descrição da transação deve ter no máximo 255 caracteres")
        @ToolParam(description = "Descrição do gasto") String description,

        @Positive(message = "O valor da transação deve ser maior que zero")
        @ToolParam(description = "Valor do gasto (em centavos)") long amount,

        @NotNull(message = "A categoria da transação é obrigatória")
        @ToolParam(description = "Categoria de uma transação") Category category) {
}
