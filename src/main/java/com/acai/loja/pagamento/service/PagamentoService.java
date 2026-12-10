package com.acai.loja.pagamento.service;

import com.acai.loja.exception.BusinessException;
import com.acai.loja.exception.ResourceNotFoundException;
import com.acai.loja.itempedido.repository.ItemPedidoRepository;
import com.acai.loja.pagamento.dto.PagamentoRequestDTO;
import com.acai.loja.pagamento.dto.PagamentoResponseDTO;
import com.acai.loja.pagamento.model.FormaPagamento;
import com.acai.loja.pagamento.model.PagamentoModel;
import com.acai.loja.pagamento.repository.PagamentoRepository;
import com.acai.loja.pedido.model.PedidoModel;
import com.acai.loja.pedido.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final PedidoRepository pedidoRepository;
    private final ItemPedidoRepository itemPedidoRepository;

    private PagamentoResponseDTO converterParaDTO(PagamentoModel model) {
        return new PagamentoResponseDTO(
                model.getIdPagamento(),
                model.getPedido().getIdPedido(),
                model.getFormaPagamento().name(),
                model.getValorPago(),
                model.getDataPagamento()
        );
    }

    private FormaPagamento converterForma(String texto) {
        // aceita "PIX", "Cartão", "cartao", etc.
        String normalizado = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();

        try {
            return FormaPagamento.valueOf(normalizado);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(
                    "Forma de pagamento inválida. Use: dinheiro, pix ou cartao");
        }
    }

    @Transactional(readOnly = true)
    public List<PagamentoResponseDTO> listarTodos() {
        return pagamentoRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public PagamentoResponseDTO buscarPorId(Integer id) {
        return pagamentoRepository.findById(id)
                .map(this::converterParaDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Pagamento não encontrado"));
    }

    public PagamentoResponseDTO registrarPagamento(PagamentoRequestDTO dto) {

        PedidoModel pedido = pedidoRepository.findById(dto.idPedido())
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));

        if (pedido.getStatus() != PedidoModel.StatusPedido.aberto) {
            throw new BusinessException(
                    "Só é possível pagar pedidos com status 'aberto'", HttpStatus.CONFLICT);
        }

        if (pagamentoRepository.existsByPedidoIdPedido(pedido.getIdPedido())) {
            throw new BusinessException("Este pedido já possui pagamento", HttpStatus.CONFLICT);
        }

        if (itemPedidoRepository.findByPedidoIdPedido(pedido.getIdPedido()).isEmpty()) {
            throw new BusinessException("O pedido não possui itens");
        }

        if (pedido.getValorTotal().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("O valor total do pedido deve ser maior que zero");
        }

        PagamentoModel pagamento = new PagamentoModel();
        pagamento.setPedido(pedido);
        pagamento.setFormaPagamento(converterForma(dto.formaPagamento()));
        pagamento.setValorPago(pedido.getValorTotal());

        PagamentoModel salvo = pagamentoRepository.save(pagamento);

        pedido.setStatus(PedidoModel.StatusPedido.pago);
        pedido.setPagamento(salvo);

        return converterParaDTO(salvo);
    }

    /** Estorno: remove o pagamento e reabre o pedido. */
    public void estornarPagamento(Integer id) {

        PagamentoModel pagamento = pagamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pagamento não encontrado"));

        PedidoModel pedido = pagamento.getPedido();
        pedido.setStatus(PedidoModel.StatusPedido.aberto);
        pedido.setPagamento(null);

        pagamentoRepository.delete(pagamento);
    }
}
