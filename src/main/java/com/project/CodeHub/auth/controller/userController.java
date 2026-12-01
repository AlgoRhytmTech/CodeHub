package com.project.CodeHub.auth.controller;
 

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.auth.service.AuthService;


@RestController
@ResponseBody
@RequestMapping("/api/auth")
public class userController {
	
	private AuthService authservice;
	
	
	
	public userController(AuthService authService) {
		this.authservice=authService;
	}

	@PostMapping("/register")
	public String Register(@RequestBody Users user) {
		
		return authservice.registerService(user);
	}
	
	@PostMapping("/login")
	public String Login(@RequestBody Users user) {
		String input=user.getEmail();
		String Password=user.getPassword();
		String result=authservice.loginService(input,Password);
		if(!result.isEmpty()) {
			return result;
		}
		return "";
	}
	
	@PostMapping("/forgot-password")
	public String forgotPassword(@RequestBody Users user) {
		String input=user.getEmail();
		return authservice.forgotPasswordService(input);
	}
	
	
	
	@PostMapping("/verify-otp")
	public String VerifyOtp(@RequestBody Users user) {
		String email=user.getEmail();
		String input=user.getOtp();
		String password=user.getPassword();
		return authservice.verifyOtpService(email,input,password);
	}
	
	@PostMapping("/updateProfile")
	public String UpdateDetails(@RequestParam String name,@RequestParam String bio) {
		
		return authservice.updateService(name,bio);
	}
	
	@PostMapping("/sendOTP")
	public String sendOtp() {
		
		return authservice.sendOtpService();
	}
	
	@PostMapping("/verify")
	public String verify(@RequestParam String otp) {
		
		return authservice.verifyMailService(otp);
	}
	
}
