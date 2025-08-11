package com.dico.project.projectservice.repository;

import com.dico.project.projectservice.model.MaterialRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialRecordRepository extends JpaRepository<MaterialRecord, Long> {
}