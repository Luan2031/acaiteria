package com.acai.loja.pedido.repository;

import com.acai.loja.pedido.model.PedidoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<PedidoModel, Integer> {

    List<PedidoModel> findByStatusOrderByDataPedidoDesc(PedidoModel.StatusPedido status);

    List<PedidoModel> findAllByOrderByDataPedidoDesc();
}
