package com.servicehub.api.repositories;
import com.servicehub.api.models.CatalogService;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CatalogServiceRepository extends JpaRepository<CatalogService, Long> {}