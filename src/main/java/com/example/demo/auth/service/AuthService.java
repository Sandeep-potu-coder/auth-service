package com.example.demo.auth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.auth.exception.InvalidCredentialsException;
import com.example.demo.auth.exception.UserAlreadyExistsException;
import com.example.demo.dto.AuthRequest;
import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private PasswordEncoder passwordEncoder;
//	@Autowired
//	private AuthenticationManager authenticationManager;
	@Autowired
	private JwtService jwtService;

	public void register(RegisterRequest request) {
		if (userRepository.existsByUsername(request.getUsername())) {
			throw new UserAlreadyExistsException("Username already exists");
		}
    
		User user = new User();
		user.setUsername(request.getUsername());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setRole("ROLE_USER");
		userRepository.save(user);
	}

	public AuthResponse login(AuthRequest request) {
//		var authToken = new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword());
//		authenticationManager.authenticate(authToken);

		 User user = userRepository.findByUsername(request.getUsername())
	                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

	        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
	            throw new InvalidCredentialsException("Invalid username or password");
	        }
		
		String token = jwtService.generateToken(user.getUsername(),user.getRole());
		return new AuthResponse(token);
	}
}
