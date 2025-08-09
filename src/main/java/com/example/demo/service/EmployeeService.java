package com.example.demo.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.demo.model.Employee;
import com.example.demo.repository.EmployeeRepository;

@Service
public class EmployeeService {
	
	@Autowired
	EmployeeRepository employeeRepository;


	public String addEmployee(Employee employee) {
		
		employeeRepository.save(employee);
		return "Employée ajouté avec succès.";

	}

	public Page<Employee> listEmployee(int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
		return employeeRepository.findAll(pageable);
	}

	public Employee employeeById(Long id) {

		Optional<Employee> employee = employeeRepository.findById(id);

		if (employee.isPresent()) {
			return employee.get();
		} else {
			return null;
		}

	}


	public String updateEmployee(Long id, Employee employee) {

		Optional<Employee> existant = employeeRepository.findById(id);

		if (existant.isPresent()) {
			
			existant.get().setNom(employee.getNom());
			existant.get().setPrenom(employee.getPrenom());
			existant.get().setEmail(employee.getEmail());
			existant.get().setPoste(employee.getPoste());
			existant.get().setDateEmbauche(employee.getDateEmbauche());

			employeeRepository.save(existant.get());

			return "Employée modifié avec succès.";
			
		} else {
			return null;
		}
	}

	public String deleteEmployee(Long id) {

		employeeRepository.deleteById(id);
		
		return "Employée supprimé avec succès.";
	}

}
