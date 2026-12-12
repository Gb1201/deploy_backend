package backend.backend.dtos;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class ResultadoRequestDTO {

    @NotNull(message = "Gols do time de casa sao obrigatorios")
    @Min(value = 0, message = "Gols nao pode ser negativo")
    private Integer golsTimeCasa;

    @NotNull(message = "Gols do time de fora sao obrigatorios")
    @Min(value = 0, message = "Gols nao pode ser negativo")
    private Integer golsTimeFora;

    /**
     * Opcional. Autores dos gols do Flamengo (um nome por gol; "Gol contra" para gol contra do adversario).
     * Se informado, a quantidade deve ser igual aos gols do Flamengo. Se omitido, nenhum ponto extra e concedido.
     */
    private List<String> artilheiros;

    public ResultadoRequestDTO() {}
    public ResultadoRequestDTO(Integer golsTimeCasa, Integer golsTimeFora) {
        this.golsTimeCasa = golsTimeCasa; this.golsTimeFora = golsTimeFora;
    }
    public Integer getGolsTimeCasa() { return golsTimeCasa; }
    public void setGolsTimeCasa(Integer v) { this.golsTimeCasa = v; }
    public Integer getGolsTimeFora() { return golsTimeFora; }
    public void setGolsTimeFora(Integer v) { this.golsTimeFora = v; }
    public List<String> getArtilheiros() { return artilheiros; }
    public void setArtilheiros(List<String> artilheiros) { this.artilheiros = artilheiros; }
}