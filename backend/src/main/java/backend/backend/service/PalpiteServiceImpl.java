package backend.backend.service;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import backend.backend.dtos.PalpiteRequestDTO;
import backend.backend.dtos.PalpiteResponseDTO;
import backend.backend.dtos.PalpiteUpdateRequestDTO;
import backend.backend.dtos.PontoExtraRequestDTO;
import backend.backend.enums.StatusPartida;
import backend.backend.exception.BusinessException;
import backend.backend.exception.ResourceNotFoundException;
import backend.backend.interfaces.PalpiteService;
import backend.backend.model.Palpite;
import backend.backend.model.Participante;
import backend.backend.model.Partida;
import backend.backend.repository.PalpiteRepository;
import backend.backend.repository.ParticipanteRepository;
import backend.backend.repository.PartidaRepository;

import backend.backend.util.JogadoresFlamengo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PalpiteServiceImpl implements PalpiteService {

    private final PalpiteRepository palpiteRepository;
    private final PartidaRepository partidaRepository;
    private final ParticipanteRepository participanteRepository;

    public PalpiteServiceImpl(PalpiteRepository palpiteRepository,
                              PartidaRepository partidaRepository,
                              ParticipanteRepository participanteRepository) {
        this.palpiteRepository = palpiteRepository;
        this.partidaRepository = partidaRepository;
        this.participanteRepository = participanteRepository;
    }

    @Override
    public PalpiteResponseDTO registrar(PalpiteRequestDTO dto) {
        Participante participante = participanteRepository.findById(dto.getParticipanteId())
                .orElseThrow(() -> new ResourceNotFoundException("Participante", dto.getParticipanteId()));

        Partida partida = partidaRepository.findById(dto.getPartidaId())
                .orElseThrow(() -> new ResourceNotFoundException("Partida", dto.getPartidaId()));

        if (partida.getStatus() == StatusPartida.ENCERRADA) {
            throw new BusinessException("Nao e possivel registrar palpite em partida ja encerrada.");
        }
        if (partida.getStatus() == StatusPartida.CANCELADA) {
            throw new BusinessException("Nao e possivel registrar palpite em partida cancelada.");
        }
        if (palpiteRepository.existsByParticipanteAndPartida(participante, partida)) {
            throw new BusinessException(
                "Participante '" + participante.getNomeCompleto() + "' ja registrou palpite para esta partida."
            );
        }

        Palpite palpite = new Palpite(participante, partida, dto.getPalpiteGolsCasa(), dto.getPalpiteGolsFora());

        List<String> artilheiros = JogadoresFlamengo.validarENormalizar(dto.getArtilheiros());
        if (!artilheiros.isEmpty() && artilheiros.size() != palpite.getPalpiteGolsFlamengo()) {
            throw new BusinessException(
                "Informe um jogador para cada gol do Flamengo palpitado (" + palpite.getPalpiteGolsFlamengo()
                + "), ou deixe os artilheiros em branco."
            );
        }
        palpite.setArtilheiros(artilheiros);
        return toResponseDTO(palpiteRepository.save(palpite));
    }

    /**
     * Edita o placar e os artilheiros de um palpite existente.
     * Se a partida ja estiver encerrada, os pontos do palpite sao recalculados.
     */
    @Override
    public PalpiteResponseDTO atualizar(Long id, PalpiteUpdateRequestDTO dto) {
        Palpite palpite = findOrThrow(id);
        Partida partida = palpite.getPartida();

        if (partida.getStatus() == StatusPartida.CANCELADA) {
            throw new BusinessException("Nao e possivel editar palpite de partida cancelada.");
        }

        palpite.setPalpiteGolsCasa(dto.getPalpiteGolsCasa());
        palpite.setPalpiteGolsFora(dto.getPalpiteGolsFora());

        List<String> artilheiros = JogadoresFlamengo.validarENormalizar(dto.getArtilheiros());
        if (!artilheiros.isEmpty() && artilheiros.size() != palpite.getPalpiteGolsFlamengo()) {
            throw new BusinessException(
                "Informe um jogador para cada gol do Flamengo palpitado (" + palpite.getPalpiteGolsFlamengo()
                + "), ou deixe os artilheiros em branco."
            );
        }
        palpite.getArtilheiros().clear();
        palpite.getArtilheiros().addAll(artilheiros);

        if (partida.isEncerrada() && partida.temResultado()) {
            recalcular(palpite, partida);
        }
        return toResponseDTO(palpiteRepository.save(palpite));
    }

    /**
     * Ajusta o ponto extra de um palpite.
     *   pontosExtra 0/1 -> valor manual (so apos o encerramento da partida); nao e sobrescrito por recalculos.
     *   pontosExtra null -> volta ao calculo automatico baseado nos artilheiros.
     */
    @Override
    public PalpiteResponseDTO atualizarPontoExtra(Long id, PontoExtraRequestDTO dto) {
        Palpite palpite = findOrThrow(id);
        Partida partida = palpite.getPartida();

        if (dto.getPontosExtra() == null) {
            palpite.setPontosExtraManual(false);
            if (partida.isEncerrada() && partida.temResultado()) {
                palpite.setPontosExtra(calcularPontoExtra(palpite, partida, partida.getGolsFlamengo()));
                palpite.setCalculadoEm(LocalDateTime.now());
            } else {
                palpite.setPontosExtra(0);
            }
        } else {
            if (!partida.isEncerrada()) {
                throw new BusinessException("O ponto extra so pode ser ajustado apos o encerramento da partida.");
            }
            palpite.setPontosExtra(dto.getPontosExtra());
            palpite.setPontosExtraManual(true);
            palpite.setCalculadoEm(LocalDateTime.now());
        }
        return toResponseDTO(palpiteRepository.save(palpite));
    }

    @Override
    @Transactional(readOnly = true)
    public PalpiteResponseDTO buscarPorId(Long id) {
        return toResponseDTO(palpiteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Palpite", id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PalpiteResponseDTO> listarPorPartida(Long partidaId) {
        return palpiteRepository.findByPartidaIdComDetalhes(partidaId)
                .stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PalpiteResponseDTO> listarPorParticipante(Long participanteId) {
        return palpiteRepository.findByParticipanteIdComDetalhes(participanteId)
                .stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    /**
     * =========================================================================
     * REGRA DE NEGOCIO: CALCULO DE PONTUACAO
     * =========================================================================
     *
     * Exemplo: Palmeiras x Flamengo, resultado real 1x2
     *
     *   Palpite 1x2 (placar exato)            --> 3 pontos
     *   Palpite 0x2 (acertou gols do Flamengo) --> 1 ponto
     *   Palpite 1x1 (nao acertou nada)         --> 0 pontos
     *
     * O Flamengo e sempre o time de referencia para a regra do 1 ponto,
     * independentemente de ser mandante ou visitante.
     *
     * PONTO EXTRA: se o participante informou quem fez os gols do Flamengo e acertou
     * TODOS os autores (ordem irrelevante, repeticoes contam), ganha +1 ponto, somado
     * aos pontos base. Exige que o resultado tenha os artilheiros registrados e que o
     * Flamengo tenha marcado ao menos um gol.
     * =========================================================================
     */
    @Override
    public void calcularPontuacoes(Long partidaId) {
        Partida partida = partidaRepository.findById(partidaId)
                .orElseThrow(() -> new ResourceNotFoundException("Partida", partidaId));

        if (!partida.temResultado()) {
            throw new BusinessException("A partida ainda nao tem resultado registrado.");
        }

        List<Palpite> palpites = palpiteRepository.findByPartida(partida);
        palpites.forEach(palpite -> recalcular(palpite, partida));
        palpiteRepository.saveAll(palpites);
    }

    /**
     * Recalcula pontos base e ponto extra de um palpite com base no resultado real.
     * O ponto extra ajustado manualmente e preservado.
     */
    private void recalcular(Palpite palpite, Partida partida) {
        int golsCasaReal = partida.getGolsTimeCasa();
        int golsForaReal = partida.getGolsTimeFora();
        int golsFlamengoReal = partida.getGolsFlamengo();

        palpite.setPontos(calcularPontos(palpite, golsCasaReal, golsForaReal, golsFlamengoReal));
        if (!palpite.isPontosExtraManual()) {
            palpite.setPontosExtra(calcularPontoExtra(palpite, partida, golsFlamengoReal));
        }
        palpite.setCalculadoEm(LocalDateTime.now());
    }

    private Palpite findOrThrow(Long id) {
        return palpiteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Palpite", id));
    }

    /**
     * Logica central de calculo para um unico palpite.
     *
     * @param palpite          o palpite do participante
     * @param golsCasaReal     resultado real do time de casa
     * @param golsForaReal     resultado real do time de fora
     * @param golsFlamengoReal gols do Flamengo no resultado real
     * @return 3, 1 ou 0
     */
    private int calcularPontos(Palpite palpite, int golsCasaReal, int golsForaReal, int golsFlamengoReal) {
        // Verificacao 1: placar exato (3 pontos)
        boolean acertouPlacarExato =
                palpite.getPalpiteGolsCasa() == golsCasaReal &&
                palpite.getPalpiteGolsFora() == golsForaReal;

        if (acertouPlacarExato) {
            return 3;
        }

        // Verificacao 2: acertou os gols do Flamengo (1 ponto)
        boolean acertouGolsFlamengo =
                palpite.getPalpiteGolsFlamengo() != null &&
                palpite.getPalpiteGolsFlamengo() == golsFlamengoReal;

        if (acertouGolsFlamengo) {
            return 1;
        }

        return 0;
    }

    /** 1 se acertou todos os autores dos gols do Flamengo; 0 caso contrario. */
    private int calcularPontoExtra(Palpite palpite, Partida partida, int golsFlamengoReal) {
        List<String> reais = partida.getArtilheiros();
        List<String> palpitados = palpite.getArtilheiros();

        if (golsFlamengoReal == 0) return 0;
        if (reais == null || reais.isEmpty()) return 0;
        if (palpitados == null || palpitados.isEmpty()) return 0;

        return JogadoresFlamengo.mesmosArtilheiros(palpitados, reais) ? 1 : 0;
    }

    private PalpiteResponseDTO toResponseDTO(Palpite p) {
        PalpiteResponseDTO dto = new PalpiteResponseDTO();
        dto.setId(p.getId());
        dto.setParticipanteId(p.getParticipante().getId());
        dto.setParticipanteNome(p.getParticipante().getNomeCompleto());
        dto.setPartidaId(p.getPartida().getId());
        dto.setPartidaNome(p.getPartida().getNomeExibicao());
        dto.setPalpiteGolsCasa(p.getPalpiteGolsCasa());
        dto.setPalpiteGolsFora(p.getPalpiteGolsFora());
        dto.setPalpiteGolsFlamengo(p.getPalpiteGolsFlamengo());
        dto.setPalpiteGolsAdversario(p.getPalpiteGolsAdversario());
        dto.setPontos(p.getPontosTotais());
        dto.setPontosBase(p.getPontos());
        dto.setPontosExtra(p.getPontosExtra());
        dto.setPontosExtraManual(p.isPontosExtraManual());
        dto.setArtilheiros(new ArrayList<>(p.getArtilheiros()));
        dto.setCriadoEm(p.getCriadoEm());
        dto.setCalculadoEm(p.getCalculadoEm());
        return dto;
    }
}