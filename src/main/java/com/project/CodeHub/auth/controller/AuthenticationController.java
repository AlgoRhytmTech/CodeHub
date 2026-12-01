package com.project.CodeHub.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthenticationController {
	@Autowired
	private HttpSession session;
	
	
	@GetMapping("/login")
	public String ShowLogin(@RequestParam(required = false) String redirect,
	        Model model) {
		model.addAttribute("redirect", redirect);
		return "auth/login";
	}
	
	@GetMapping("/register")
	public String ShowRegister() {
		return "auth/register";
	}
	
	@GetMapping("/forgot-Password")
	public String ShowForgotPassword() {
		if (session.getAttribute("loggedInUser") == null) {
	        return "redirect:/login";
	    }
		return "auth/forgot-password";
	}
	
	@GetMapping("/verify-mail")
	public String VerifyOtp() {
		if (session.getAttribute("loggedInUser") == null) {
	        return "redirect:/login";
	    }
		return "auth/verify-mail";
	}
	
	@GetMapping("/logout")
	public String Logout() {
		session.invalidate();
		return "redirect:/";
	}
	
}
