package com.acai.loja.tamanho.repository;

import com.acai.loja.tamanho.model.TamanhoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TamanhoRepository extends JpaRepository<TamanhoModel, Integer> {
}
