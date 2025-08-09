package com.example.demo.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.demo.model.Utilisateur;
import com.example.demo.repository.UtilisateurRepository;
import com.labo.api.request.PasswordChange;


@Service
public class UtilisateurService {

	@Autowired
	UtilisateurRepository utilisateurRepository;

	@Autowired
	PasswordEncoder encoder;
	
	@Autowired
	RestTemplate restTemplate;

	public String addUtilisateur(Utilisateur utilisateur) {
		
		utilisateur.setPassword(encoder.encode(utilisateur.getPassword()));
		utilisateurRepository.save(utilisateur);
		return "Utilisateur ajouté avec succès.";

	}

	public Page<Utilisateur> listUtilisateur(int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
		return utilisateurRepository.findAll(pageable);
	}

	public Utilisateur utilisateurById(Long id) {

		Optional<Utilisateur> utilisateur = utilisateurRepository.findById(id);

		if (utilisateur.isPresent()) {
			return utilisateur.get();
		} else {
			return null;
		}

	}

	public Utilisateur utilisateurByToken(String token) {

		Optional<Utilisateur> utilisateur = utilisateurRepository.findByJwtToken(token);

		if (utilisateur.isPresent()) {
			return utilisateur.get();
		} else {
			return null;
		}

	}

	public String updateUtilisateur(Long id, Utilisateur utilisateur) {

		Optional<Utilisateur> existant = utilisateurRepository.findById(id);

		if (existant.isPresent()) {
			
			existant.get().setNom(utilisateur.getNom());
			existant.get().setPrenom(utilisateur.getPrenom());
			existant.get().setEmail(utilisateur.getEmail());
			existant.get().setTelephone(utilisateur.getTelephone());
			existant.get().setTypeUtilisateur(utilisateur.getTypeUtilisateur());

			utilisateurRepository.save(existant.get());

			return "Utilisateur modifié avec succès.";
			
		} else {
			return null;
		}
	}
	
	public String updatePassword(PasswordChange passwordChange) {
		
		Optional<Utilisateur> existant = utilisateurRepository.findById(passwordChange.getId());
		
		existant.get().setPassword(encoder.encode(passwordChange.getPassword()));
		existant.get().setJwtToken(null);

		utilisateurRepository.save(existant.get());

		return "Mot de passe de " + existant.get().getPrenom() + " " + existant.get().getNom() + " modifié avec succès.";
	}

	public String deleteUtilisateur(Long id) {

		utilisateurRepository.deleteById(id);
		
		return "Utilisateur supprimé avec succès.";
	}

	public String logOutUtilisateur(String token) {

		Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(token);

		if (existant.isPresent()) {

			existant.get().setJwtToken(null);

			utilisateurRepository.save(existant.get());

			return "Déconnexion effectuée avec succès.";
		} else {
			return null;
		}
	}

}
