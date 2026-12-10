package com.acai.loja.pedido.model;

import com.acai.loja.itempedido.model.ItemPedidoModel;
import com.acai.loja.pagamento.model.PagamentoModel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
@Getter
@Setter
public class PedidoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    private Integer idPedido;

    @Column(name = "data_pedido", nullable = false)
    private LocalDateTime dataPedido;

    @Column(name = "valor_total", nullable = false)
    private BigDecimal valorTotal = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPedido status = StatusPedido.aberto;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedidoModel> itens = new ArrayList<>();

    @OneToOne(mappedBy = "pedido")
    private PagamentoModel pagamento;

    @PrePersist
    public void prePersist() {
        if (dataPedido == null) {
            dataPedido = LocalDateTime.now();
        }

        if (valorTotal == null) {
            valorTotal = BigDecimal.ZERO;
        }

        if (status == null) {
            status = StatusPedido.aberto;
        }
    }

    public enum StatusPedido {
        aberto,
        pago,
        cancelado
    }
}