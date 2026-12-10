package com.acai.loja.itempedido.model;

import com.acai.loja.base.model.BaseModel;
import com.acai.loja.pedido.model.PedidoModel;
import com.acai.loja.tamanho.model.TamanhoModel;
import com.acai.loja.itempedidoadicional.model.ItemPedidoAdicionalModel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "item_pedido")
@Getter
@Setter
public class ItemPedidoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item")
    private Integer idItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pedido", nullable = false)
    private PedidoModel pedido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_base", nullable = false)
    private BaseModel base;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tamanho", nullable = false)
    private TamanhoModel tamanho;

    @Column(nullable = false)
    private Integer quantidade = 1;

    @Column(name = "valor_base", nullable = false)
    private BigDecimal valorBase;

    @Column(name = "valor_tamanho", nullable = false)
    private BigDecimal valorTamanho;

    @Column(name = "valor_unitario", nullable = false)
    private BigDecimal valorUnitario;

    @OneToMany(mappedBy = "itemPedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedidoAdicionalModel> adicionais = new ArrayList<>();
}