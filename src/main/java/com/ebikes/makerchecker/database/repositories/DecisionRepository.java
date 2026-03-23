package com.ebikes.makerchecker.database.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ebikes.makerchecker.database.entities.Decision;

@Repository
public interface DecisionRepository extends JpaRepository<Decision, UUID> {

  Optional<Decision> findByRequest_Id(UUID requestId);
}
