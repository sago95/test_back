package com.example.demo.service;

import java.util.Collection;
import java.util.Objects;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.demo.model.TypeUtilisateur;
import com.example.demo.model.Utilisateur;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;


public class UserDetailsImpl implements UserDetails {

	private static final long serialVersionUID = 1L;

	private Long id;
	private String nom;
	private String prenom;
	private String username;
	@JsonIgnore
	private String password;
	private boolean etat;
	@Enumerated(EnumType.STRING)
	private TypeUtilisateur typeUtilisateur;



	public UserDetailsImpl(Long id, String nom, String prenom, String username, String password, boolean etat,
			TypeUtilisateur typeUtilisateur) {
		super();
		this.id = id;
		this.nom = nom;
		this.prenom = prenom;
		this.username = username;
		this.password = password;
		this.etat = etat;
		this.typeUtilisateur = typeUtilisateur;
	}

	public static UserDetailsImpl build(Utilisateur utilisateur) {

		return new UserDetailsImpl(
				utilisateur.getId(),
				utilisateur.getNom(),
				utilisateur.getPrenom(),
				utilisateur.getUsername(),
				utilisateur.getPassword(),
				utilisateur.isEtat(),
				utilisateur.getTypeUtilisateur()
				
				);
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return null;
	}

	public Long getId() {
		return id;
	}
	
	public String getNom() {
		return nom;
	}
	
	public String getPrenom() {
		return prenom;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public String getPassword() {
		return password;
	}
	
	public TypeUtilisateur getTypeUtilisateur() {
		return typeUtilisateur;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return etat;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		UserDetailsImpl user = (UserDetailsImpl) o;
		return Objects.equals(id, user.id);
	}

}
