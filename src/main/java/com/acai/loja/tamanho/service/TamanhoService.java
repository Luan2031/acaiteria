package com.acai.loja.tamanho.service;

import com.acai.loja.tamanho.dto.TamanhoRequestDTO;
import com.acai.loja.tamanho.dto.TamanhoResponseDTO;
import com.acai.loja.tamanho.model.TamanhoModel;
import com.acai.loja.tamanho.repository.TamanhoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TamanhoService {

    private final TamanhoRepository tamanhoRepository;

    private TamanhoResponseDTO converterParaDTO(TamanhoModel model) {
        return new TamanhoResponseDTO(
                model.getIdTamanho(),
                model.getNome(),
                model.getVolumeMl(),
                model.getPreco(),
                model.getAtivo()
        );
    }

    public List<TamanhoResponseDTO> listarTodos() {
        return tamanhoRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    public TamanhoResponseDTO criarTamanho(TamanhoRequestDTO dto) {
        TamanhoModel model = new TamanhoModel();

        model.setNome(dto.nome());
        model.setVolumeMl(dto.volumeMl());
        model.setPreco(dto.preco());
        model.setAtivo(dto.ativo() != null ? dto.ativo() : true);

        return converterParaDTO(tamanhoRepository.save(model));
    }

    public boolean deletarTamanhoPorId(Integer id) {
        if (!tamanhoRepository.existsById(id)) {
            return false;
        }

        tamanhoRepository.deleteById(id);
        return true;
    }

    public Optional<TamanhoResponseDTO> buscarPorId(Integer id) {
        return tamanhoRepository.findById(id)
                .map(this::converterParaDTO);
    }

    public TamanhoResponseDTO atualizarTamanho(
            Integer id, TamanhoRequestDTO dto) {

        Optional<TamanhoModel> existente =
                tamanhoRepository.findById(id);

        if (existente.isEmpty()) {
            return null;
        }

        TamanhoModel model = existente.get();

        model.setNome(dto.nome());
        model.setVolumeMl(dto.volumeMl());
        model.setPreco(dto.preco());

        if (dto.ativo() != null) {
            model.setAtivo(dto.ativo());
        }

        return converterParaDTO(tamanhoRepository.save(model));
    }
}