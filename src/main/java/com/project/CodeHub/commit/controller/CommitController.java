package com.project.CodeHub.commit.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.auth.repository.UserRepo;
import com.project.CodeHub.commit.dto.CommitRequestDto;
import com.project.CodeHub.commit.service.CommitService;

import jakarta.servlet.http.HttpSession;


@RestController
@RequestMapping("/api/commit")
public class CommitController {
	
	@Autowired
	private CommitService commitService;
	@Autowired
	private UserRepo userRepo;
	@Autowired
	private HttpSession session; 
	
	@PostMapping("/create")
	public String createCommit(@RequestBody CommitRequestDto dto) {
		Users user=userRepo.findByEmail(session.getAttribute("loggedInUser").toString());
		return commitService.createCommit(dto,user); 
	}
	
}
