package com.acai.loja.itempedidoadicional.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ItemPedidoAdicionalId implements Serializable {

    @Column(name = "id_item")
    private Integer idItem;

    @Column(name = "id_adicional")
    private Integer idAdicional;
}
