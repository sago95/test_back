package com.example.demo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.model.TypeUtilisateur;
import com.example.demo.model.Utilisateur;
import com.example.demo.repository.UtilisateurRepository;

@Configuration
public class CommandLineAppStartupRunner implements CommandLineRunner {
	
	@Autowired
	private UtilisateurRepository utilisateurRepository;
	
	@Value("${default.admin.password}")
	private String password;
	
	@Autowired
	PasswordEncoder encoder;
	
	@Override
	public void run(String... args) throws Exception {
		// TODO Auto-generated method stub
		
		List<Utilisateur> utilisateurs = utilisateurRepository.findAll();
		
		if(utilisateurs.isEmpty()) {
			
			Utilisateur utilisateur = new Utilisateur();
			utilisateur.setNom("DOE");
			utilisateur.setPrenom("John");
			utilisateur.setUsername("john");
			utilisateur.setPassword(encoder.encode(password));
			utilisateur.setTypeUtilisateur(TypeUtilisateur.ADMINISTRATEUR);
			utilisateur.setEtat(true);
			
			utilisateurRepository.save(utilisateur);
		}
		
	}

}
