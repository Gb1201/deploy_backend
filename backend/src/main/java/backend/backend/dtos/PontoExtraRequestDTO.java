package backend.backend.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Corpo do ajuste do ponto extra (PATCH /api/palpites/{id}/ponto-extra).
 *
 *   pontosExtra = 0 ou 1 -> define manualmente (nao e sobrescrito por recalculos)
 *   pontosExtra = null   -> volta ao calculo automatico (artilheiros)
 */
public class PontoExtraRequestDTO {

    @Min(value = 0, message = "Ponto extra deve ser 0 ou 1")
    @Max(value = 1, message = "Ponto extra deve ser 0 ou 1")
    private Integer pontosExtra;

    public PontoExtraRequestDTO() {}
    public Integer getPontosExtra() { return pontosExtra; }
    public void setPontosExtra(Integer pontosExtra) { this.pontosExtra = pontosExtra; }
}