package backend.backend.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Corpo da edicao de um palpite (PUT /api/palpites/{id}).
 * Participante e partida nao podem ser alterados; so o placar e os artilheiros.
 */
public class PalpiteUpdateRequestDTO {

    @NotNull(message = "Palpite de gols do time de casa e obrigatorio")
    @Min(value = 0, message = "Gols nao pode ser negativo")
    private Integer palpiteGolsCasa;

    @NotNull(message = "Palpite de gols do time de fora e obrigatorio")
    @Min(value = 0, message = "Gols nao pode ser negativo")
    private Integer palpiteGolsFora;

    /**
     * Opcional. Substitui a lista atual de artilheiros (um nome por gol do Flamengo).
     * Se omitido/vazio, os artilheiros do palpite sao removidos.
     */
    private List<String> artilheiros;

    public PalpiteUpdateRequestDTO() {}
    public Integer getPalpiteGolsCasa() { return palpiteGolsCasa; }
    public void setPalpiteGolsCasa(Integer v) { this.palpiteGolsCasa = v; }
    public Integer getPalpiteGolsFora() { return palpiteGolsFora; }
    public void setPalpiteGolsFora(Integer v) { this.palpiteGolsFora = v; }
    public List<String> getArtilheiros() { return artilheiros; }
    public void setArtilheiros(List<String> artilheiros) { this.artilheiros = artilheiros; }
}