package com.project.CodeHub.activity.Services;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.CodeHub.activity.Dto.ActivityDto;
import com.project.CodeHub.activity.Repository.ActivityRepo;
import com.project.CodeHub.activity.model.Activity;
import com.project.CodeHub.auth.model.Users;

import jakarta.servlet.http.HttpSession;

@Service
public class ActivityService {
	
	@Autowired
	private HttpSession session;
	@Autowired
	private ActivityRepo activityRepo;

	public String Create(ActivityDto dto) {
		try {
			
			Users user=(Users) session.getAttribute("loggedInUser");
			
			Activity activity=new Activity();
			activity.setDescription(dto.getDescription());
			activity.setTitle(dto.getTitle());
			activity.setTime(LocalDateTime.now());
			activity.setUser(user);
			
			activityRepo.save(activity);
			
			return "";
		} catch (Exception e) {
			return e.toString();
		}
	}
	
}
