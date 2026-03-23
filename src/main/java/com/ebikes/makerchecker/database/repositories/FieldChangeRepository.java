package com.ebikes.makerchecker.database.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ebikes.makerchecker.database.entities.FieldChange;

@Repository
public interface FieldChangeRepository extends JpaRepository<FieldChange, UUID> {

  List<FieldChange> findByRequest_Id(UUID requestId);
}
