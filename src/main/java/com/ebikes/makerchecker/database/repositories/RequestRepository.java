package com.ebikes.makerchecker.database.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.ebikes.makerchecker.database.entities.Request;

@Repository
public interface RequestRepository
    extends JpaRepository<Request, UUID>, JpaSpecificationExecutor<Request> {

  Optional<Request> findByServiceReference(String serviceReference);
}
