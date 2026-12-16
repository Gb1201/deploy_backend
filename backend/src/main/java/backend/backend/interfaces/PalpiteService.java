package backend.backend.interfaces;


import java.util.List;

import backend.backend.dtos.PalpiteRequestDTO;
import backend.backend.dtos.PalpiteResponseDTO;
import backend.backend.dtos.PalpiteUpdateRequestDTO;
import backend.backend.dtos.PontoExtraRequestDTO;

public interface PalpiteService {
    PalpiteResponseDTO registrar(PalpiteRequestDTO dto);
    PalpiteResponseDTO atualizar(Long id, PalpiteUpdateRequestDTO dto);
    PalpiteResponseDTO atualizarPontoExtra(Long id, PontoExtraRequestDTO dto);
    PalpiteResponseDTO buscarPorId(Long id);
    List<PalpiteResponseDTO> listarPorPartida(Long partidaId);
    List<PalpiteResponseDTO> listarPorParticipante(Long participanteId);
    void calcularPontuacoes(Long partidaId);
}