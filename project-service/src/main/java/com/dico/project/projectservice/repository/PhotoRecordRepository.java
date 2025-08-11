package com.dico.project.projectservice.repository;

import com.dico.project.projectservice.model.PhotoRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PhotoRecordRepository extends JpaRepository<PhotoRecord, Long> {
}