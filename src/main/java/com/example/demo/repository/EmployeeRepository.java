package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.demo.model.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
	
	Optional<Employee> findByEmail(String email);
	
	@Query("SELECT p FROM Employee p WHERE p.nom LIKE %:term% OR p.prenom LIKE %:term% OR p.poste LIKE %:term% OR p.email LIKE %:term%")
	List<Employee> listEmployeeByterm(String term);

}
