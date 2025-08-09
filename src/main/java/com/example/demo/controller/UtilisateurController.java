package com.example.demo.controller;

import java.util.List;
import java.util.Optional;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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

import com.example.demo.config.JwtTokenUtil;
import com.example.demo.model.TypeUtilisateur;
import com.example.demo.model.Utilisateur;
import com.example.demo.repository.UtilisateurRepository;
import com.example.demo.service.UserDetailsImpl;
import com.example.demo.service.UtilisateurService;
import com.labo.api.request.JwtResponse;
import com.labo.api.request.LoginRequest;
import com.labo.api.request.PasswordChange;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/utilisateur")
public class UtilisateurController {

	@Autowired
	AuthenticationManager authenticationManager;

	@Autowired
	UtilisateurService utilisateurService;

	@Autowired
	UtilisateurRepository utilisateurRepository;

	@Autowired
	JwtTokenUtil jwtUtils;

	@Value("${regex.password}")
	private String regexPassword;

	@Value("${regex.email}")
	private String regexEmail;

	private static final String HEADER_NAME = "Authorization";
	private static final String TOKEN_PREFIX = "Bearer ";
	private static final String TOKEN_INVALID = "Token invalide.";
	private static final String AUTH_REQUIRED = "Authentification requise.";
	private static final String UNAUTHORIZED_ACTION = "Vous n'êtes pas autorisé à faire cette action.";
	private static final String BAD_CRETENTIAL = "Login ou mot de passe incorrect.";

	@PostMapping("/login")
	public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
		
		try {
			Authentication authentication = authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUseranme(),
							loginRequest.getPassword()));
			SecurityContextHolder.getContext().setAuthentication(authentication);
			String jwt = jwtUtils.generateJwtToken(authentication);
			UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

			ResponseEntity<?> responseEntity = ResponseEntity.ok(new JwtResponse());
			
			responseEntity = ResponseEntity.ok(new JwtResponse(
					userDetails.getNom(),
					userDetails.getPrenom(),
					jwt,
					userDetails.getTypeUtilisateur()
					 ));
			
			Utilisateur utilisateur = utilisateurRepository.findById(userDetails.getId()).get();
			
			if(utilisateur != null) {
				utilisateur.setJwtToken(jwt);
				utilisateurRepository.save(utilisateur);
			}

			return responseEntity;
		} catch (BadCredentialsException e) {
			return new ResponseEntity<>(BAD_CRETENTIAL, HttpStatus.UNAUTHORIZED);
		}

	}

	@PostMapping("/add")
	public synchronized ResponseEntity<?> addUtilisateur(Utilisateur utilisateur, HttpServletRequest request) {

		String headerAuth = request.getHeader(HEADER_NAME);

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(TOKEN_PREFIX)) {

			String jwt = headerAuth.substring(7, headerAuth.length());
			Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(jwt);

			if (existant.isPresent()) {

				if (existant.get().getTypeUtilisateur().equals(TypeUtilisateur.ADMINISTRATEUR)) {

					if (utilisateur.getNom().isBlank() || utilisateur.getNom().isEmpty()) {
						return new ResponseEntity<String>("Le nom est obligatoire.", HttpStatus.BAD_REQUEST);
					} else if (utilisateur.getPrenom().isBlank() || utilisateur.getPrenom().isEmpty()) {
						return new ResponseEntity<String>("Le prénom est obligatoire.", HttpStatus.BAD_REQUEST);
					} else if (utilisateur.getUsername().isBlank() || utilisateur.getUsername().isEmpty()) {
						return new ResponseEntity<String>("Le login est obligatoire.", HttpStatus.BAD_REQUEST);
					} else if (utilisateur.getPassword().isBlank() || utilisateur.getPassword().isEmpty()) {
						return new ResponseEntity<String>("Le mot de passe est obligatoire.", HttpStatus.BAD_REQUEST);
					} else if (!utilisateur.getTypeUtilisateur().equals(TypeUtilisateur.ADMINISTRATEUR) && !utilisateur.getTypeUtilisateur().equals(TypeUtilisateur.AGENT)) {
						return new ResponseEntity<String>("Le profil est obligatoire.", HttpStatus.BAD_REQUEST);
					} else {
						
						Optional<Utilisateur> login = utilisateurRepository.findByUsername(utilisateur.getTelephone());
						
						if (login.isPresent()) {
							return new ResponseEntity<String>("Un utilisateur existe avec ce login : " + utilisateur.getUsername(), HttpStatus.BAD_REQUEST);
						} else {
							
							String response = utilisateurService.addUtilisateur(utilisateur);
							return new ResponseEntity<>(response, HttpStatus.OK);
						}
					}

				} else {
					return new ResponseEntity<>(UNAUTHORIZED_ACTION, HttpStatus.FORBIDDEN);
				}

			} else {
				return new ResponseEntity<>(TOKEN_INVALID, HttpStatus.FORBIDDEN);
			}

		} else {
			return new ResponseEntity<>(AUTH_REQUIRED, HttpStatus.FORBIDDEN);
		}

	}
	
	@PutMapping("/update/{id}")
	public synchronized ResponseEntity<?> updateUtilisateur(@PathVariable Long id, @RequestBody Utilisateur utilisateur, HttpServletRequest request) {

		String headerAuth = request.getHeader(HEADER_NAME);

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(TOKEN_PREFIX)) {

			String jwt = headerAuth.substring(7, headerAuth.length());
			Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(jwt);

			if (existant.isPresent()) {

				if (existant.get().getTypeUtilisateur().equals(TypeUtilisateur.ADMINISTRATEUR)) {

					if (utilisateur.getNom().isBlank() || utilisateur.getNom().isEmpty()) {
						return new ResponseEntity<String>("Le nom est obligatoire.", HttpStatus.BAD_REQUEST);
					} else if (utilisateur.getPrenom().isBlank() || utilisateur.getPrenom().isEmpty()) {
						return new ResponseEntity<String>("Le prénom est obligatoire.", HttpStatus.BAD_REQUEST);
					} else if (utilisateur.getUsername().isBlank() || utilisateur.getUsername().isEmpty()) {
						return new ResponseEntity<String>("Le login est obligatoire.", HttpStatus.BAD_REQUEST);
					} else if (!utilisateur.getTypeUtilisateur().equals(TypeUtilisateur.ADMINISTRATEUR) && !utilisateur.getTypeUtilisateur().equals(TypeUtilisateur.AGENT)) {
						return new ResponseEntity<String>("Le profil est obligatoire.", HttpStatus.BAD_REQUEST);
					} else {
						
						Optional<Utilisateur> login = utilisateurRepository.findByUsername(utilisateur.getUsername());
						
						if (login.isPresent() && !login.get().getId().equals(utilisateur.getId())) {
							return new ResponseEntity<String>("Un utilisateur existe avec ce login : " + utilisateur.getUsername() , HttpStatus.BAD_REQUEST);
						} else {
							
							String response = utilisateurService.updateUtilisateur(id, utilisateur);
							return new ResponseEntity<>(response, HttpStatus.OK);
						}
					}

				} else {
					return new ResponseEntity<>(UNAUTHORIZED_ACTION, HttpStatus.FORBIDDEN);
				}

			} else {
				return new ResponseEntity<>(TOKEN_INVALID, HttpStatus.FORBIDDEN);
			}

		} else {
			return new ResponseEntity<>(AUTH_REQUIRED, HttpStatus.FORBIDDEN);
		}

	}
	
	@PutMapping("/update/password")
	public synchronized ResponseEntity<?> updatePassword(@Valid @RequestBody PasswordChange passwordChange, HttpServletRequest request) {

		String headerAuth = request.getHeader(HEADER_NAME);

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(TOKEN_PREFIX)) {

			String jwt = headerAuth.substring(7, headerAuth.length());
			Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(jwt);

			if (existant.isPresent()) {

				if (existant.get().getTypeUtilisateur().equals(TypeUtilisateur.ADMINISTRATEUR)) {

					if (passwordChange.getPassword().isBlank() || passwordChange.getPassword().isEmpty()) {
						return new ResponseEntity<String>("Le nouveau mot de passe est obligatoire.", HttpStatus.BAD_REQUEST);
					} else {
						
						Optional<Utilisateur> utilisateur = utilisateurRepository.findById(passwordChange.getId());
						
						if (!utilisateur.isPresent()) {
							return new ResponseEntity<String>("Aucun utilisateur trouvé." , HttpStatus.BAD_REQUEST);
						} else {
							
							String response = utilisateurService.updatePassword(passwordChange);
							return new ResponseEntity<>(response, HttpStatus.OK);
						}
					}

				} else {
					return new ResponseEntity<>(UNAUTHORIZED_ACTION, HttpStatus.FORBIDDEN);
				}

			} else {
				return new ResponseEntity<>(TOKEN_INVALID, HttpStatus.FORBIDDEN);
			}

		} else {
			return new ResponseEntity<>(AUTH_REQUIRED, HttpStatus.FORBIDDEN);
		}

	}
	
	@GetMapping("/list")
	public ResponseEntity<?> listUtilisateur(@RequestParam int page, @RequestParam int size, HttpServletRequest request) {

		String headerAuth = request.getHeader(HEADER_NAME);

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(TOKEN_PREFIX)) {

			String jwt = headerAuth.substring(7, headerAuth.length());
			Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(jwt);

			if (existant.isPresent()) {

				if (existant.get().getTypeUtilisateur().equals(TypeUtilisateur.ADMINISTRATEUR)) {

					Page<Utilisateur> utilisateurs = utilisateurService.listUtilisateur(page, size);
                    return new ResponseEntity<>(utilisateurs, HttpStatus.OK);
                    
				} else {
					return new ResponseEntity<>(UNAUTHORIZED_ACTION, HttpStatus.FORBIDDEN);
				}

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

				if (existant.get().getTypeUtilisateur().equals(TypeUtilisateur.ADMINISTRATEUR)) {

					List<Utilisateur> utilisateurs = utilisateurRepository.listUserByterm(term);
                    return new ResponseEntity<>(utilisateurs, HttpStatus.OK);
                    
				} else {
					return new ResponseEntity<>(UNAUTHORIZED_ACTION, HttpStatus.FORBIDDEN);
				}

			} else {
				return new ResponseEntity<>(TOKEN_INVALID, HttpStatus.FORBIDDEN);
			}

		} else {
			return new ResponseEntity<>(AUTH_REQUIRED, HttpStatus.FORBIDDEN);
		}

	}
	
	@GetMapping("/find/{id}")
	public ResponseEntity<?> utilisateurById(@PathVariable Long id, HttpServletRequest request) {

		String headerAuth = request.getHeader(HEADER_NAME);

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(TOKEN_PREFIX)) {

			String jwt = headerAuth.substring(7, headerAuth.length());
			Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(jwt);

			if (existant.isPresent()) {

				if (existant.get().getTypeUtilisateur().equals(TypeUtilisateur.ADMINISTRATEUR)) {

					Utilisateur utilisateur = utilisateurService.utilisateurById(id);
                    return new ResponseEntity<>(utilisateur, HttpStatus.OK);
                    
				} else {
					return new ResponseEntity<>(UNAUTHORIZED_ACTION, HttpStatus.FORBIDDEN);
				}

			} else {
				return new ResponseEntity<>(TOKEN_INVALID, HttpStatus.FORBIDDEN);
			}

		} else {
			return new ResponseEntity<>(AUTH_REQUIRED, HttpStatus.FORBIDDEN);
		}

	}
	
	@DeleteMapping("/delete/{id}")
	public ResponseEntity<?> deleteUtilisateur(@PathVariable Long id, HttpServletRequest request) {

		String headerAuth = request.getHeader(HEADER_NAME);

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(TOKEN_PREFIX)) {

			String jwt = headerAuth.substring(7, headerAuth.length());
			Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(jwt);

			if (existant.isPresent()) {

				if (existant.get().getTypeUtilisateur().equals(TypeUtilisateur.ADMINISTRATEUR)) {

					String utilisateur = utilisateurService.deleteUtilisateur(id);
                    return new ResponseEntity<>(utilisateur, HttpStatus.OK);
                    
				} else {
					return new ResponseEntity<>(UNAUTHORIZED_ACTION, HttpStatus.FORBIDDEN);
				}

			} else {
				return new ResponseEntity<>(TOKEN_INVALID, HttpStatus.FORBIDDEN);
			}

		} else {
			return new ResponseEntity<>(AUTH_REQUIRED, HttpStatus.FORBIDDEN);
		}

	}
	
	@GetMapping("/logout")
	public ResponseEntity<?> logoutUtilisateur(HttpServletRequest request) {

		String headerAuth = request.getHeader(HEADER_NAME);

		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(TOKEN_PREFIX)) {

			String jwt = headerAuth.substring(7, headerAuth.length());
			Optional<Utilisateur> existant = utilisateurRepository.findByJwtToken(jwt);

			if (existant.isPresent()) {
				
				String utilisateur = utilisateurService.logOutUtilisateur(jwt);
                return new ResponseEntity<>(utilisateur, HttpStatus.OK);

			} else {
				return new ResponseEntity<>(TOKEN_INVALID, HttpStatus.FORBIDDEN);
			}

		} else {
			return new ResponseEntity<>(AUTH_REQUIRED, HttpStatus.FORBIDDEN);
		}

	}

}
