package com.servicehub.api.repositories;
import com.servicehub.api.models.ServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {}