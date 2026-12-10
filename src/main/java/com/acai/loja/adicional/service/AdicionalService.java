
package com.acai.loja.adicional.service;

import com.acai.loja.adicional.dto.AdicionalRequestDTO;
import com.acai.loja.adicional.dto.AdicionalResponseDTO;
import com.acai.loja.adicional.model.AdicionalModel;
import com.acai.loja.adicional.repository.AdicionalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdicionalService {

    private final AdicionalRepository adicionalRepository;

    private AdicionalResponseDTO converterParaDTO(AdicionalModel model) {
        return new AdicionalResponseDTO(
                model.getIdAdicional(),
                model.getNome(),
                model.getPreco(),
                model.getAtivo()
        );
    }

    public List<AdicionalResponseDTO> listarTodos() {
        return adicionalRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    public AdicionalResponseDTO criarAdicional(AdicionalRequestDTO dto) {

        AdicionalModel model = new AdicionalModel();

        model.setNome(dto.nome());
        model.setPreco(dto.preco());
        model.setAtivo(dto.ativo() != null ? dto.ativo() : true);

        AdicionalModel salvo = adicionalRepository.save(model);

        return converterParaDTO(salvo);
    }

    public boolean deletarAdicionalPorId(Integer id) {

        if (!adicionalRepository.existsById(id)) {
            return false;
        }

        adicionalRepository.deleteById(id);

        return true;
    }

    public Optional<AdicionalResponseDTO> buscarPorId(Integer id) {

        return adicionalRepository.findById(id)
                .map(this::converterParaDTO);
    }

    public AdicionalResponseDTO atualizarAdicional(
            Integer id,
            AdicionalRequestDTO dto) {

        Optional<AdicionalModel> existente =
                adicionalRepository.findById(id);

        if (existente.isEmpty()) {
            return null;
        }

        AdicionalModel model = existente.get();

        model.setNome(dto.nome());
        model.setPreco(dto.preco());

        if (dto.ativo() != null) {
            model.setAtivo(dto.ativo());
        }

        AdicionalModel atualizado =
                adicionalRepository.save(model);

        return converterParaDTO(atualizado);
    }
}
