package com.project.CodeHub.auth.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.auth.model.Users.UserStatus;
import com.project.CodeHub.auth.repository.UserRepo;

import jakarta.servlet.http.HttpSession;

@Service
public class AuthService {
	
	
	private final  UserRepo userRepo;
	
	private final  HttpSession session;
	
	private final VerifyMailService verifyMailService;
	
	private final ResetMailService resetMailService;
	
	public AuthService(UserRepo userRepo, HttpSession session, VerifyMailService verifyMailService, ResetMailService resetMailService){
		this.userRepo=userRepo;
		this.session=session;
		this.resetMailService=resetMailService;
		this.verifyMailService=verifyMailService;
	}
	
	public String registerService(Users user) {
		
		if(userRepo.existsByEmail(user.getEmail())) {
			return "Email already exist.";
		}
		else if(userRepo.existsByUserName(user.getUserName())) {
			return "UserName already exist.";
		}
		else {
			user.setRegisterdAt(LocalDateTime.now());
			
			userRepo.save(user);
			return "Registration Successfull";
		}
		
	}
	
	public String loginService(String input,String password) {
			
			if(!userRepo.existsByEmailOrUserName(input,input)) {
				
				return "User not found";
			}
			Users user1=userRepo.findByEmailOrUserName(input,input);
			if(!user1.getPassword().equals(password)) {
				
				return "Incorrect Password";
			}
			
			session.setAttribute("loggedInUser",user1);

			return "";
	}	
	
	public String forgotPasswordService(String input) {
			try {
				if(!userRepo.existsByEmail(input)) {
					return "Incorrect Email";
				}
				Users user=userRepo.findByEmail(input);
				SecureRandom secureRandom=new SecureRandom();
				
				String otp=100000+secureRandom.nextInt(900000)+"";
				user.setOtp(otp);
				user.setGeneratedAt(LocalDateTime.now());
				userRepo.save(user);
				resetMailService.sendOtpMail(user);
				
				return "OTP is sended to your registered email	";
			} catch (Exception e) {
				return "Something went wrong. Please try again.";
			}
		
	}
	
	public String verifyOtpService(String email,String input,String password) {
		
		try {
			Users user=userRepo.findByEmail(email);
			if(!input.equals(user.getOtp())) {
				System.err.print(input+" "+user.getOtp());
				return "Otp does not match";
			}
			if(!LocalDateTime.now().isBefore(user.getGeneratedAt().plusMinutes(5))) {
				return "Otp expired";
			}
			user.setPassword(password);
			userRepo.save(user);
			return "";
			
		} catch (Exception e) {
			return "Something went wrong. Please try again.";
		}
	}
	
	public String updateService(String name,String bio) {
		try {
			
			Users user=(Users) session.getAttribute("loggedInUser");
			if(name!=null) {
				user.setDisplayName(name);
			}
			user.setBio(bio);
			userRepo.save(user);
			
			return "";
		} catch (Exception e) {
			return e.toString();
		}
	}
	
	public String sendOtpService() {
		try {
			
			Users user=(Users) session.getAttribute("loggedInUser");
			SecureRandom secureRandom=new SecureRandom();
			
			String otp=100000+secureRandom.nextInt(900000)+"";
			user.setOtp(otp);
			user.setGeneratedAt(LocalDateTime.now());
			userRepo.save(user);
			verifyMailService.sendOtpMail(user);
			
			return "";
		} catch (Exception e) {
			return e.toString();
		}
	}

	public String verifyMailService(String otp) {
		try {
			Users user=(Users) session.getAttribute("loggedInUser");
			if(!otp.equals(user.getOtp())) {
				System.err.print(otp+" "+user.getOtp());
			
				return "Otp does not match";
			}
			if(!LocalDateTime.now().isBefore(user.getGeneratedAt().plusMinutes(5))) {
				System.err.println("Otp expired");
				return "Otp expired";
			}
			user.setStatus(UserStatus.verified);;
			userRepo.save(user);
			System.err.println("sss");
			return "";
			
		} catch (Exception e) {
			return e.toString();
		}
	}
	
}
