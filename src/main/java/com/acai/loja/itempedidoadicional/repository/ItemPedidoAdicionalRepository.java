package com.acai.loja.itempedidoadicional.repository;

import com.acai.loja.itempedidoadicional.model.ItemPedidoAdicionalId;
import com.acai.loja.itempedidoadicional.model.ItemPedidoAdicionalModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemPedidoAdicionalRepository
        extends JpaRepository<ItemPedidoAdicionalModel, ItemPedidoAdicionalId> {

    List<ItemPedidoAdicionalModel> findByItemPedidoIdItem(Integer idItem);

    List<ItemPedidoAdicionalModel> findByItemPedidoPedidoIdPedido(Integer idPedido);
}
