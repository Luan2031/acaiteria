package com.acai.loja.base.repository;

import com.acai.loja.base.model.BaseModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BaseRepository extends JpaRepository<BaseModel, Integer> {
}
