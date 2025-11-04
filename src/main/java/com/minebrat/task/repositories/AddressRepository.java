package com.minebrat.task.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minebrat.task.entity.AddressEntity;

public interface AddressRepository extends JpaRepository<AddressEntity, Long> {
}
