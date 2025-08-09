package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.demo.model.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
	
	Optional<Utilisateur> findByUsername(String username);
	Optional<Utilisateur> findByTelephone(String telephone);
	Optional<Utilisateur> findByEmail(String email);
	Optional<Utilisateur> findByJwtToken(String jwtToken);
	
	@Query("SELECT p FROM Utilisateur p WHERE p.nom LIKE %:term% OR p.prenom LIKE %:term% OR p.email LIKE %:term% OR p.telephone LIKE %:term%")
	List<Utilisateur> listUserByterm(String term);

}
