package com.acai.loja.adicional.repository;

import com.acai.loja.adicional.model.AdicionalModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdicionalRepository extends JpaRepository<AdicionalModel, Integer> {
}
