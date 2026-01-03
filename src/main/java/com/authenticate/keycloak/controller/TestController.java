package com.authenticate.keycloak.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("hasRole('client_rol_admin') or hasRole('client_rol_admin')")
public class TestController {
	@GetMapping("/hello-1")
	public String helloAdmin() {
		return "helo admin keykcloack";
	}
	
	@GetMapping("/hello-2")
	@PreAuthorize("hasRole('client_rol_user') or hasRole('client_rol_admin')")
	public String helloUser() {
		return "hello user keyklcoka";
	}
	
	
	@GetMapping("/hello-3")
	@PreAuthorize("hasRole('client_rol_administrator') or hasRole('client_rol_admin')")
	public String helloAdmnistratorr() {
		return "hello administrator keyklcoka";
	}
}
