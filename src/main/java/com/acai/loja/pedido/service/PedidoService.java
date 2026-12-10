package com.acai.loja.pedido.service;

import com.acai.loja.exception.BusinessException;
import com.acai.loja.exception.ResourceNotFoundException;
import com.acai.loja.itempedido.service.ItemPedidoService;
import com.acai.loja.pedido.dto.PedidoRequestDTO;
import com.acai.loja.pedido.dto.PedidoResponseDTO;
import com.acai.loja.pedido.model.PedidoModel;
import com.acai.loja.pedido.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ItemPedidoService itemPedidoService;

    private PedidoResponseDTO converterParaDTO(PedidoModel model) {
        return new PedidoResponseDTO(
                model.getIdPedido(),
                model.getDataPedido(),
                model.getValorTotal(),
                model.getStatus().name(),
                model.getPagamento() != null
                        ? model.getPagamento().getFormaPagamento().name()
                        : null,
                model.getItens().stream()
                        .map(itemPedidoService::converterParaDTO)
                        .toList()
        );
    }

    private PedidoModel buscarModel(Integer id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarTodos(String status) {

        List<PedidoModel> pedidos = (status == null || status.isBlank())
                ? pedidoRepository.findAllByOrderByDataPedidoDesc()
                : pedidoRepository.findByStatusOrderByDataPedidoDesc(converterStatus(status));

        return pedidos.stream().map(this::converterParaDTO).toList();
    }

    public PedidoResponseDTO criarPedido() {
        PedidoModel model = new PedidoModel();

        model.setValorTotal(BigDecimal.ZERO);
        model.setStatus(PedidoModel.StatusPedido.aberto);

        return converterParaDTO(pedidoRepository.save(model));
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO buscarPorId(Integer id) {
        return converterParaDTO(buscarModel(id));
    }

    /**
     * Pedido aberto pode ser cancelado; pedido cancelado pode ser reaberto.
     * "pago" só é atingido pelo registro de pagamento; pedido pago só volta via estorno.
     */
    public PedidoResponseDTO atualizarStatus(Integer id, PedidoRequestDTO dto) {

        PedidoModel pedido = buscarModel(id);
        PedidoModel.StatusPedido novo = converterStatus(dto.status());

        if (pedido.getStatus() == PedidoModel.StatusPedido.pago) {
            throw new BusinessException(
                    "Pedido pago não pode ser alterado; estorne o pagamento primeiro",
                    HttpStatus.CONFLICT);
        }

        if (novo == PedidoModel.StatusPedido.pago) {
            throw new BusinessException(
                    "Para marcar como pago, registre o pagamento em /pagamento/criar");
        }

        pedido.setStatus(novo);

        return converterParaDTO(pedido);
    }

    public void deletarPedidoPorId(Integer id) {

        PedidoModel pedido = buscarModel(id);

        if (pedido.getStatus() == PedidoModel.StatusPedido.pago) {
            throw new BusinessException(
                    "Pedido pago não pode ser excluído; estorne o pagamento primeiro",
                    HttpStatus.CONFLICT);
        }

        pedidoRepository.delete(pedido);
    }

    private PedidoModel.StatusPedido converterStatus(String texto) {
        try {
            return PedidoModel.StatusPedido.valueOf(texto.trim().toLowerCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Status inválido. Use: aberto, pago ou cancelado");
        }
    }
}
