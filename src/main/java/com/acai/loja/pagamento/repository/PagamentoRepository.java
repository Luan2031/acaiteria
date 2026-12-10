package com.acai.loja.pagamento.repository;

import com.acai.loja.pagamento.model.PagamentoModel;
import com.acai.loja.pedido.model.PedidoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PagamentoRepository extends JpaRepository<PagamentoModel, Integer> {

    boolean existsByPedidoIdPedido(Integer idPedido);

    Optional<PagamentoModel> findByPedidoIdPedido(Integer idPedido);

    @Query("""
            select p from PagamentoModel p
            where p.dataPagamento >= :inicio
              and p.dataPagamento < :fim
              and p.pedido.status = :status
            order by p.dataPagamento
            """)
    List<PagamentoModel> buscarNoPeriodo(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("status") PedidoModel.StatusPedido status);
}
