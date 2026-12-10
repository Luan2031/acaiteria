package com.acai.loja.itempedido.repository;

import com.acai.loja.itempedido.model.ItemPedidoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemPedidoRepository extends JpaRepository<ItemPedidoModel, Integer> {

    List<ItemPedidoModel> findByPedidoIdPedido(Integer idPedido);
}
