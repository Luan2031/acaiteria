package com.acai.loja.base.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "base")
@Getter
@Setter
public class BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_base")
    private Integer idBase;

    @Column(nullable = false, unique = true, length = 50)
    private String nome;

    @Column(name = "valor_base", nullable = false)
    private BigDecimal valorBase;

    @Column(nullable = false)
    private Boolean ativo = true;
}
