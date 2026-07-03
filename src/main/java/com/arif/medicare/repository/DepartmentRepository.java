package com.arif.medicare.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.arif.medicare.entity.Department;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Integer> {
	boolean existsByNameIgnoreCase(String name);

	Optional<Department> findByNameIgnoreCase(String name);
}
