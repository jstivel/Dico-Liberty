package com.dico.project.projectservice.repository;

import com.dico.project.projectservice.model.MasterItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MasterItemRepository extends JpaRepository<MasterItem, Long> {
    Optional<MasterItem> findByItem(String item);
}