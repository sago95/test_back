package com.labo.api.request;

import com.example.demo.model.TypeUtilisateur;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public class JwtResponse {
	
	private String nom;
	private String prenom;
	private String token;
	@Enumerated(EnumType.STRING)
	private TypeUtilisateur typeUtilisateur;

	public JwtResponse() {
		super();
		// TODO Auto-generated constructor stub
	}


	public JwtResponse(String nom, String prenom, String token, TypeUtilisateur typeUtilisateur) {
		super();
		this.nom = nom;
		this.prenom = prenom;
		this.token = token;
		this.typeUtilisateur = typeUtilisateur;
	}

	public String getNom() {
		return nom;
	}


	public void setNom(String nom) {
		this.nom = nom;
	}


	public String getPrenom() {
		return prenom;
	}


	public void setPrenom(String prenom) {
		this.prenom = prenom;
	}


	public String getToken() {
		return token;
	}


	public void setToken(String token) {
		this.token = token;
	}


	public TypeUtilisateur getTypeUtilisateur() {
		return typeUtilisateur;
	}


	public void setTypeUtilisateur(TypeUtilisateur typeUtilisateur) {
		this.typeUtilisateur = typeUtilisateur;
	}


}
