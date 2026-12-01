package com.project.CodeHub.PullRequest.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.CodeHub.PullRequest.Services.PullRequestServices;
import com.project.CodeHub.PullRequest.dto.PullRequestDto;
import com.project.CodeHub.PullRequest.model.PullRequest;
import com.project.CodeHub.PullRequest.model.PullRequest.PullRequestStatus;
import com.project.CodeHub.PullRequest.repository.PullRequestRepo;
import com.project.CodeHub.activity.Dto.ActivityDto;
import com.project.CodeHub.activity.Services.ActivityService;

@RestController
@RequestMapping("/api/pullRequest")
public class PullRequestController {
	
	@Autowired
	private PullRequestServices pullRequestServices;
	@Autowired
	private PullRequestRepo pullRequestRepo;
	@Autowired
	private ActivityService activityService;
	
	
	@PostMapping("/create")
	public String Create(@RequestBody PullRequestDto dto) {
		
		
		return pullRequestServices.createPullRequest(dto);
	}
	
	@PostMapping("/merge/{id}")
	public String Merge(@PathVariable Long id) {
		return pullRequestServices.Merge(id);
	}
	
	@PostMapping("/status/{id}")
	public String UpdateStatus(@PathVariable Long id) {
		try {
			
			PullRequest pullRequest=pullRequestRepo.findById(id).orElseThrow();
			pullRequest.setStatus(PullRequestStatus.CLOSED);
			ActivityDto dto1=new ActivityDto();
			dto1.setTitle("Closed pull request ");
			dto1.setDescription("Closed pull request ");
			
			pullRequestRepo.save(pullRequest);
			activityService.Create(dto1);
			
			return "";
		} catch (Exception e) {
			return e.toString();
		}
	}
}
