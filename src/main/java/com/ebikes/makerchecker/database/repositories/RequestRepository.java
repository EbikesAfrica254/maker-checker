package com.ebikes.makerchecker.database.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.enums.RequestStatus;

@Repository
public interface RequestRepository
    extends JpaRepository<Request, UUID>, JpaSpecificationExecutor<Request> {

  boolean existsByEntityIdAndStatus(UUID entityId, RequestStatus status);

  Optional<Request> findByServiceReference(String serviceReference);
}
