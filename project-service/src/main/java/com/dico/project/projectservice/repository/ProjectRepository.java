package com.dico.project.projectservice.repository;

import com.dico.project.projectservice.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    // Busca proyectos donde el técnico externo, interno o de empalmería sea el mismo
    List<Project> findByExternalTechnicianUsernameOrInternalTechnicianUsernameOrEmpalmeriaTechnicianUsername(
            String externalUsername, String internalUsername, String empalmeriaUsername

    );
}