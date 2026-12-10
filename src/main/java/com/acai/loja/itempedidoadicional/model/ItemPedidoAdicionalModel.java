package com.acai.loja.itempedidoadicional.model;

import com.acai.loja.adicional.model.AdicionalModel;
import com.acai.loja.itempedido.model.ItemPedidoModel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "item_pedido_adicional")
@Getter
@Setter
public class ItemPedidoAdicionalModel {

    @EmbeddedId
    private ItemPedidoAdicionalId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idItem")
    @JoinColumn(name = "id_item")
    private ItemPedidoModel itemPedido;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idAdicional")
    @JoinColumn(name = "id_adicional")
    private AdicionalModel adicional;

    @Column(name = "preco_adicional", nullable = false)
    private BigDecimal precoAdicional;
}