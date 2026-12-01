package com.project.CodeHub.repository.controller;
 
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.project.CodeHub.Collaborator.Services.CollaboratorService;
import com.project.CodeHub.Collaborator.dto.CollaboratorRequestDto;
import com.project.CodeHub.auth.dto.UserSearchDto;
import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.auth.model.Users.UserStatus;
import com.project.CodeHub.auth.repository.UserRepo;
import com.project.CodeHub.repository.model.repository;
import com.project.CodeHub.repository.repository.repositoryRepo;
import com.project.CodeHub.repository.services.Reposervices;

		
import jakarta.servlet.http.HttpSession;



@RestController
@ResponseBody
@RequestMapping("/api/repo")
public class repoController {
	
	@Autowired
	private Reposervices reposervices;
	@Autowired
	private HttpSession session;
	@Autowired
	private repositoryRepo repo;
	@Autowired
	private UserRepo userRepo;
	@Autowired
	private CollaboratorService collaboratorService;
	
	
	@PostMapping("/create")
	public String createRepo(@RequestBody repository repo  ) {
		System.err.print("home");
		return reposervices.create(repo);
	}
	
	@PostMapping("/{id}/files")
	public String addFiles(@PathVariable Long id,@RequestParam String currentPath,@RequestParam MultipartFile[] files,@RequestParam Long filesChanged,@RequestParam String branch) {
		
		return reposervices.add(id,currentPath,files,filesChanged,branch);
	}
	
	@DeleteMapping("/{id}")
	public String deleteRepo(@PathVariable Long id) {
		return reposervices.delete(id);
	}
	
	@DeleteMapping("/{id}/file")
	public String deletefiles(@PathVariable Long id,@RequestParam String name,@RequestParam String path,@RequestParam String branch) {
		
		return reposervices.deletefile(id,name,path,branch);
	}
	
	@GetMapping("/{id}/users/search")
	public List<UserSearchDto> search(
	        @PathVariable Long id,
	        @RequestParam String keyword) {

	    Users user=(Users) session.getAttribute("loggedInUser");

	    if(user==null) {
	        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
	    }

	    repository reposit=repo.findById(id).orElse(null);

	    if(reposit==null) {
	        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
	    }

	    if(reposit.getOwner().getId()!=user.getId()) {
	        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
	    }

	    if(keyword==null || keyword.trim().length()<2) {
	        return new ArrayList<>();
	    }

	    List<Users> list=userRepo.findTop10ByStatusAndUserNameContainingIgnoreCase(
	            UserStatus.verified,keyword.trim());

	    List<UserSearchDto> result=new ArrayList<>();

	    for(Users u:list) {
	        result.add(new UserSearchDto(
	                u.getId(),
	                u.getUserName(),
	                u.getDisplayName()
	        ));
	    }

	    return result;
	}
	
	@PostMapping("/{id}/collaborator")
	public ResponseEntity<String> collab(
	        @PathVariable Long id,
	        @RequestBody CollaboratorRequestDto request) {

	    Users user=(Users) session.getAttribute("loggedInUser");

	    if(user==null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Please login first");
	    }

	    return collaboratorService.add(id,user,request);
	}
	
}
