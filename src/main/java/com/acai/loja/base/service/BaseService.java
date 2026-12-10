package com.acai.loja.base.service;

import com.acai.loja.base.dto.BaseRequestDTO;
import com.acai.loja.base.dto.BaseResponseDTO;
import com.acai.loja.base.model.BaseModel;
import com.acai.loja.base.repository.BaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BaseService {

    private final BaseRepository baseRepository;

    private BaseResponseDTO converterParaDTO(BaseModel model) {
        return new BaseResponseDTO(
                model.getIdBase(),
                model.getNome(),
                model.getValorBase(),
                model.getAtivo()
        );
    }

    public List<BaseResponseDTO> listarTodos() {
        return baseRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    public BaseResponseDTO criarBase(BaseRequestDTO dto) {
        BaseModel model = new BaseModel();

        model.setNome(dto.nome());
        model.setValorBase(dto.valorBase());
        model.setAtivo(dto.ativo() != null ? dto.ativo() : true);

        return converterParaDTO(baseRepository.save(model));
    }

    public boolean deletarBasePorId(Integer id) {
        if (!baseRepository.existsById(id)) {
            return false;
        }

        baseRepository.deleteById(id);
        return true;
    }

    public Optional<BaseResponseDTO> buscarPorId(Integer id) {
        return baseRepository.findById(id)
                .map(this::converterParaDTO);
    }

    public BaseResponseDTO atualizarBase(Integer id, BaseRequestDTO dto) {
        Optional<BaseModel> existente = baseRepository.findById(id);

        if (existente.isEmpty()) {
            return null;
        }

        BaseModel model = existente.get();

        model.setNome(dto.nome());
        model.setValorBase(dto.valorBase());

        if (dto.ativo() != null) {
            model.setAtivo(dto.ativo());
        }

        return converterParaDTO(baseRepository.save(model));
    }
}