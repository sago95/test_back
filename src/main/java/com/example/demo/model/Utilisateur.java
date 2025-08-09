package com.example.demo.model;

import java.util.Date;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Utilisateur {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String nom;
	private String prenom;
	@JsonIgnore
	private String password;
	private String username;
	private String telephone;
	private String email;
	private String jwtToken;
	@CreationTimestamp
	private Date dateAjout;
	@UpdateTimestamp
	private Date dateModification;
	private boolean etat = true;
	@Enumerated(EnumType.STRING)
	private TypeUtilisateur typeUtilisateur;
	
	
	public Utilisateur() {
		super();
		// TODO Auto-generated constructor stub
	}



	public Utilisateur(Long id, String nom, String prenom, String password, String username, String telephone,
			String email, String jwtToken, Date dateAjout, Date dateModification, boolean etat,
			TypeUtilisateur typeUtilisateur) {
		super();
		this.id = id;
		this.nom = nom;
		this.prenom = prenom;
		this.password = password;
		this.username = username;
		this.telephone = telephone;
		this.email = email;
		this.jwtToken = jwtToken;
		this.dateAjout = dateAjout;
		this.dateModification = dateModification;
		this.etat = etat;
		this.typeUtilisateur = typeUtilisateur;
	}




	public Long getId() {
		return id;
	}


	public void setId(Long id) {
		this.id = id;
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


	public String getPassword() {
		return password;
	}


	public void setPassword(String password) {
		this.password = password;
	}


	public String getUsername() {
		return username;
	}


	public void setUsername(String username) {
		this.username = username;
	}


	public String getTelephone() {
		return telephone;
	}


	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}


	public String getEmail() {
		return email;
	}


	public void setEmail(String email) {
		this.email = email;
	}


	public String getJwtToken() {
		return jwtToken;
	}


	public void setJwtToken(String jwtToken) {
		this.jwtToken = jwtToken;
	}


	public Date getDateAjout() {
		return dateAjout;
	}


	public void setDateAjout(Date dateAjout) {
		this.dateAjout = dateAjout;
	}


	public Date getDateModification() {
		return dateModification;
	}


	public void setDateModification(Date dateModification) {
		this.dateModification = dateModification;
	}


	public boolean isEtat() {
		return etat;
	}


	public void setEtat(boolean etat) {
		this.etat = etat;
	}



	public TypeUtilisateur getTypeUtilisateur() {
		return typeUtilisateur;
	}



	public void setTypeUtilisateur(TypeUtilisateur typeUtilisateur) {
		this.typeUtilisateur = typeUtilisateur;
	}
	

}
