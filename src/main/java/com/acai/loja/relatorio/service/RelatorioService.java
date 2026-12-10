package com.acai.loja.relatorio.service;

import com.acai.loja.exception.BusinessException;
import com.acai.loja.pagamento.model.PagamentoModel;
import com.acai.loja.pagamento.repository.PagamentoRepository;
import com.acai.loja.pedido.model.PedidoModel;
import com.acai.loja.relatorio.dto.FaturamentoDiarioDTO;
import com.acai.loja.relatorio.dto.RelatorioResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RelatorioService {

    private final PagamentoRepository pagamentoRepository;

    /** Faturamento do período [inicio, fim], ambos os dias incluídos. Só pedidos com status 'pago'. */
    public RelatorioResponseDTO faturamentoPorPeriodo(LocalDate inicio, LocalDate fim) {

        List<PagamentoModel> pagamentos = buscar(inicio, fim);

        BigDecimal total = somar(pagamentos);
        long quantidade = pagamentos.size();

        BigDecimal ticketMedio = quantidade == 0
                ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(quantidade), 2, RoundingMode.HALF_UP);

        Map<String, BigDecimal> porForma = new LinkedHashMap<>();
        for (PagamentoModel p : pagamentos) {
            porForma.merge(p.getFormaPagamento().name(), p.getValorPago(), BigDecimal::add);
        }

        return new RelatorioResponseDTO(inicio, fim, quantidade, total, ticketMedio, porForma);
    }

    /** Fechamento de caixa dia a dia (mais recente primeiro). */
    public List<FaturamentoDiarioDTO> faturamentoDiario(LocalDate inicio, LocalDate fim) {

        Map<LocalDate, List<PagamentoModel>> porDia = new TreeMap<>(java.util.Comparator.reverseOrder());

        for (PagamentoModel p : buscar(inicio, fim)) {
            porDia.computeIfAbsent(p.getDataPagamento().toLocalDate(), d -> new java.util.ArrayList<>())
                    .add(p);
        }

        return porDia.entrySet().stream()
                .map(e -> new FaturamentoDiarioDTO(
                        e.getKey(), e.getValue().size(), somar(e.getValue())))
                .toList();
    }

    private List<PagamentoModel> buscar(LocalDate inicio, LocalDate fim) {

        if (inicio == null || fim == null) {
            throw new BusinessException("Informe o início e o fim do período");
        }
        if (fim.isBefore(inicio)) {
            throw new BusinessException("A data final não pode ser anterior à data inicial");
        }

        return pagamentoRepository.buscarNoPeriodo(
                inicio.atStartOfDay(),
                fim.plusDays(1).atStartOfDay(),
                PedidoModel.StatusPedido.pago);
    }

    private BigDecimal somar(List<PagamentoModel> pagamentos) {
        return pagamentos.stream()
                .map(PagamentoModel::getValorPago)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
