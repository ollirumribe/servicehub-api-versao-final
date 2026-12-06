package com.servicehub.servicehub_api.repository;

import com.servicehub.servicehub_api.model.ServiceOffering;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface serviceOfferingRepository extends JpaRepository<ServiceOffering, Long> {

    Page<ServiceOffering> findByActiveTrue(Pageable pageable);
}
