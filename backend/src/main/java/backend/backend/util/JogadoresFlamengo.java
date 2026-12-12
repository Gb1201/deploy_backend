package backend.backend.util;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import backend.backend.exception.BusinessException;

/**
 * Elenco do Flamengo usado no palpite de artilheiros.
 * Aceita variacoes de caixa e acentos ("saul niguez" -> "Saúl Ñíguez")
 * e sempre devolve o nome canonico.
 */
public final class JogadoresFlamengo {

    /** Opcao para gol marcado por jogador adversario (gol contra a favor do Flamengo). */
    public static final String GOL_CONTRA = "Gol contra";

    public static final List<String> ELENCO = List.of(
        "Agustín Rossi",
        "Andrew",
        "Dyogo Alves",
        "Guillermo Varela",
        "Emerson Royal",
        "Ayrton Lucas",
        "Alex Sandro",
        "Léo Ortiz",
        "Léo Pereira",
        "Danilo",
        "Vitão",
        "João Victor",
        "Erick Pulgar",
        "Jorginho",
        "Evertton Araújo",
        "Saúl Ñíguez",
        "Giorgian de Arrascaeta",
        "Lucas Paquetá",
        "Jorge Carrascal",
        "Nicolás de la Cruz",
        "Luiz Araújo",
        "Pedro",
        "Anthony Valencia",
        "Samuel Lino",
        "Gonzalo Plata",
        "Bruno Henrique",
        "Joaquín Freitas"
    );

    private static final Map<String, String> POR_NOME_NORMALIZADO = new LinkedHashMap<>();

    static {
        for (String nome : ELENCO) POR_NOME_NORMALIZADO.put(normalizar(nome), nome);
        POR_NOME_NORMALIZADO.put(normalizar(GOL_CONTRA), GOL_CONTRA);
    }

    private JogadoresFlamengo() {}

    /** Lista de opcoes validas (elenco + gol contra), para exibir no front. */
    public static List<String> opcoes() {
        List<String> opcoes = new ArrayList<>(ELENCO);
        opcoes.add(GOL_CONTRA);
        return opcoes;
    }

    /**
     * Valida e converte cada nome para o nome canonico.
     * Retorna lista vazia se a entrada for nula/vazia. Repeticoes sao permitidas
     * (um jogador pode marcar mais de um gol).
     */
    public static List<String> validarENormalizar(List<String> nomes) {
        List<String> resultado = new ArrayList<>();
        if (nomes == null) return resultado;
        for (String nome : nomes) {
            String canonico = nome == null ? null : POR_NOME_NORMALIZADO.get(normalizar(nome));
            if (canonico == null) {
                throw new BusinessException("Jogador invalido: '" + nome + "'. Use um jogador do elenco do Flamengo.");
            }
            resultado.add(canonico);
        }
        return resultado;
    }

    /** Compara duas listas de artilheiros ignorando a ordem (considera repeticoes). */
    public static boolean mesmosArtilheiros(List<String> a, List<String> b) {
        return contar(a).equals(contar(b));
    }

    private static Map<String, Integer> contar(List<String> nomes) {
        Map<String, Integer> contagem = new HashMap<>();
        if (nomes != null) nomes.forEach(n -> contagem.merge(n, 1, Integer::sum));
        return contagem;
    }

    private static String normalizar(String s) {
        String semAcento = Normalizer.normalize(s.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toLowerCase().replaceAll("\\s+", " ");
    }
}