package com.athleet.academy.assessment.repository;

import com.athleet.academy.assessment.domain.AssessmentNorm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface AssessmentNormRepository extends JpaRepository<AssessmentNorm, UUID> {

    List<AssessmentNorm> findByParameterIdIn(Collection<UUID> parameterIds);

    List<AssessmentNorm> findByParameterId(UUID parameterId);

    boolean existsByParameterId(UUID parameterId);
}
