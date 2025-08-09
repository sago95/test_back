package com.example.demo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Employee;
import com.example.demo.model.Utilisateur;
import com.example.demo.repository.EmployeeRepository;
import com.example.demo.repository.UtilisateurRepository;
import com.example.demo.service.EmployeeService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {


	@Autowired
	EmployeeRepository employeeRepository;

	@Autowired
	EmployeeService employeeService;
	
	@Autowired
	UtilisateurRepository utilisateurRepository;

	private static final String HEADER_NAME = "Authorization";
	private static final String TOKEN_PREFIX = "Bearer ";
	private static final String TOKEN_INVALID = "Token invalide.";
	private static final String AUTH_REQUIRED = "Authentification requise.";


	@PostMapping("/add")
	public synchronized ResponseEntity<?> addEmployee(Employee employee, HttpServletRequest request) {

		String headerAuth = request.getHeader(HEADER_NAME);

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(TOKEN_PREFIX)) {

			String jwt = headerAuth.substring(7, headerAuth.length());
			Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(jwt);

			if (existant.isPresent()) {

				if (employee.getNom().isBlank() || employee.getNom().isEmpty()) {
					return new ResponseEntity<String>("Le nom est obligatoire.", HttpStatus.BAD_REQUEST);
				} else if (employee.getPrenom().isBlank() || employee.getPrenom().isEmpty()) {
					return new ResponseEntity<String>("Le prénom est obligatoire.", HttpStatus.BAD_REQUEST);
				} else if (employee.getEmail().isBlank() || employee.getEmail().isEmpty()) {
					return new ResponseEntity<String>("L'e-mail est obligatoire.", HttpStatus.BAD_REQUEST);
				} else if (employee.getPoste().isBlank() || employee.getPoste().isEmpty()) {
					return new ResponseEntity<String>("Le poste est obligatoire.", HttpStatus.BAD_REQUEST);
				} else {
					
					Optional<Employee> email = employeeRepository.findByEmail(employee.getEmail());
					
					if (email.isPresent()) {
						return new ResponseEntity<String>("Un employée existe avec cet e-mail : " + employee.getEmail(), HttpStatus.BAD_REQUEST);
					} else {
						
						String response = employeeService.addEmployee(employee);
						return new ResponseEntity<>(response, HttpStatus.OK);
					}
				}

			} else {
				return new ResponseEntity<>(TOKEN_INVALID, HttpStatus.FORBIDDEN);
			}

		} else {
			return new ResponseEntity<>(AUTH_REQUIRED, HttpStatus.FORBIDDEN);
		}

	}
	
	@PutMapping("/update/{id}")
	public synchronized ResponseEntity<?> updateUtilisateur(@PathVariable Long id, @RequestBody Employee employee, HttpServletRequest request) {

		String headerAuth = request.getHeader(HEADER_NAME);

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(TOKEN_PREFIX)) {

			String jwt = headerAuth.substring(7, headerAuth.length());
			Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(jwt);

			if (existant.isPresent()) {

				if (employee.getNom().isBlank() || employee.getNom().isEmpty()) {
					return new ResponseEntity<String>("Le nom est obligatoire.", HttpStatus.BAD_REQUEST);
				} else if (employee.getPrenom().isBlank() || employee.getPrenom().isEmpty()) {
					return new ResponseEntity<String>("Le prénom est obligatoire.", HttpStatus.BAD_REQUEST);
				} else if (employee.getEmail().isBlank() || employee.getEmail().isEmpty()) {
					return new ResponseEntity<String>("L'e-mail est obligatoire.", HttpStatus.BAD_REQUEST);
				} else if (employee.getPoste().isBlank() || employee.getPoste().isEmpty()) {
					return new ResponseEntity<String>("Le poste est obligatoire.", HttpStatus.BAD_REQUEST);
				} else if (employee.getDateEmbauche() == null) {
					return new ResponseEntity<String>("Le date d'embauche est obligatoire.", HttpStatus.BAD_REQUEST);
				} else if (employee.getDateEmbauche() == null) {
					return new ResponseEntity<String>("Le date d'embauche est obligatoire.", HttpStatus.BAD_REQUEST);
				} else {
					
					Optional<Employee> email = employeeRepository.findByEmail(employee.getEmail());
					
					if (email.isPresent() && !email.get().getId().equals(employee.getId())) {
						return new ResponseEntity<String>("Un employée existe avec cet e-mail : " + employee.getEmail() , HttpStatus.BAD_REQUEST);
					} else {
						
						String response = employeeService.updateEmployee(id, employee);
						return new ResponseEntity<>(response, HttpStatus.OK);
					}
				}

			} else {
				return new ResponseEntity<>(TOKEN_INVALID, HttpStatus.FORBIDDEN);
			}

		} else {
			return new ResponseEntity<>(AUTH_REQUIRED, HttpStatus.FORBIDDEN);
		}

	}
	
	
	@GetMapping("/list")
	public ResponseEntity<?> listEmployee(@RequestParam int page, @RequestParam int size, HttpServletRequest request) {

		String headerAuth = request.getHeader(HEADER_NAME);

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(TOKEN_PREFIX)) {

			String jwt = headerAuth.substring(7, headerAuth.length());
			Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(jwt);

			if (existant.isPresent()) {

				Page<Employee> employees = employeeService.listEmployee(page, size);
                return new ResponseEntity<>(employees, HttpStatus.OK);

			} else {
				return new ResponseEntity<>(TOKEN_INVALID, HttpStatus.FORBIDDEN);
			}

		} else {
			return new ResponseEntity<>(AUTH_REQUIRED, HttpStatus.FORBIDDEN);
		}

	}
	
	@GetMapping("/list/search")
	public ResponseEntity<?> listSearch(@RequestParam String term, HttpServletRequest request) {

		String headerAuth = request.getHeader(HEADER_NAME);

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(TOKEN_PREFIX)) {

			String jwt = headerAuth.substring(7, headerAuth.length());
			Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(jwt);

			if (existant.isPresent()) {

				List<Employee> employees = employeeRepository.listEmployeeByterm(term);
                return new ResponseEntity<>(employees, HttpStatus.OK);

			} else {
				return new ResponseEntity<>(TOKEN_INVALID, HttpStatus.FORBIDDEN);
			}

		} else {
			return new ResponseEntity<>(AUTH_REQUIRED, HttpStatus.FORBIDDEN);
		}

	}
	
	@GetMapping("/find/{id}")
	public ResponseEntity<?> employeeById(@PathVariable Long id, HttpServletRequest request) {

		String headerAuth = request.getHeader(HEADER_NAME);

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(TOKEN_PREFIX)) {

			String jwt = headerAuth.substring(7, headerAuth.length());
			Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(jwt);

			if (existant.isPresent()) {

				Employee employee = employeeService.employeeById(id);
                return new ResponseEntity<>(employee, HttpStatus.OK);

			} else {
				return new ResponseEntity<>(TOKEN_INVALID, HttpStatus.FORBIDDEN);
			}

		} else {
			return new ResponseEntity<>(AUTH_REQUIRED, HttpStatus.FORBIDDEN);
		}

	}
	
	@DeleteMapping("/delete/{id}")
	public ResponseEntity<?> deleteEmployee(@PathVariable Long id, HttpServletRequest request) {

		String headerAuth = request.getHeader(HEADER_NAME);

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(TOKEN_PREFIX)) {

			String jwt = headerAuth.substring(7, headerAuth.length());
			Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(jwt);

			if (existant.isPresent()) {

				String employee = employeeService.deleteEmployee(id);
                return new ResponseEntity<>(employee, HttpStatus.OK);

			} else {
				return new ResponseEntity<>(TOKEN_INVALID, HttpStatus.FORBIDDEN);
			}

		} else {
			return new ResponseEntity<>(AUTH_REQUIRED, HttpStatus.FORBIDDEN);
		}

	}
	

}
