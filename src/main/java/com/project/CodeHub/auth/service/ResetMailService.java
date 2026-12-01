package com.project.CodeHub.auth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.project.CodeHub.auth.model.Users;

@Service
public class ResetMailService {
	
	@Autowired
	private JavaMailSender javaMailSender;
	
	public void sendOtpMail(Users user) throws Exception {
		SimpleMailMessage mailMessage=new SimpleMailMessage();
		
		String subject="Welcome to CodeHub, Please verify OTP";
		String message="Hello "+user.getDisplayName()+"\nWelcome to CodeHub\n Use the following OTP to reset your password\n\n OTP: "+user.getOtp()+"\n\n This OTP will expire in 5 minutes. For security reasons, never share this code with anyone.\n\n\n Thankyou \n Team CodeHub";          
		mailMessage.setTo(user.getEmail());
		mailMessage.setSubject(subject);
		mailMessage.setText(message);
		
		javaMailSender.send(mailMessage);
	}
	
}
