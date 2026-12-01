package com.project.CodeHub.PullRequest.Services;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.CodeHub.Branch.Service.BranchService;
import com.project.CodeHub.PullRequest.dto.PullRequestDto;
import com.project.CodeHub.PullRequest.model.PullRequest;
import com.project.CodeHub.PullRequest.model.PullRequest.PullRequestStatus;
import com.project.CodeHub.PullRequest.model.PullRequestFile;
import com.project.CodeHub.PullRequest.model.PullRequestFile.ChangeType;
import com.project.CodeHub.PullRequest.repository.PullRequestFileRepo;
import com.project.CodeHub.PullRequest.repository.PullRequestRepo;
import com.project.CodeHub.activity.Dto.ActivityDto;
import com.project.CodeHub.activity.Services.ActivityService;
import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.repository.model.repository;
import com.project.CodeHub.repository.repository.repositoryRepo;

import jakarta.servlet.http.HttpSession;

@Service
public class PullRequestServices {
	
	@Autowired
	private HttpSession httpSession;
	@Autowired
	private PullRequestRepo pullRequestRepo;
	@Autowired
	private repositoryRepo repositoryRepo;
	@Autowired
	private PullRequestFileRepo pullRequestFileRepo;
	@Autowired
	private BranchService branchService;
	@Autowired
	private ActivityService activityService;
	
	public String createPullRequest(PullRequestDto dto) {
		try {
			
			Users user=(Users) httpSession.getAttribute("loggedInUser");
			repository reposit=repositoryRepo.findById(dto.getRepositoryId()).orElseThrow();
			
			PullRequest request=new PullRequest();
			request.setCreatedAt(LocalDateTime.now());
			request.setDescription(dto.getDescription());
			request.setRepository(reposit);
			request.setSourceBranch(dto.getSourceBranch());
			request.setStatus(PullRequestStatus.OPEN);
			request.setTargetBranch(dto.getTargetBranch());
			request.setTitle(dto.getTitle());
			request.setUser(user);
			
			pullRequestRepo.save(request);
			
			Path sourcePath=Paths.get(reposit.getPath(),dto.getSourceBranch());
			Path targetPath=Paths.get(reposit.getPath(),dto.getTargetBranch());
			
			List<List<String>> files=branchService.Compare(sourcePath, targetPath);
			
			
			
			for (List<String> str : files) {
				PullRequestFile file=new PullRequestFile();
				file.setPullRequest(request);
				if(str.get(0).equals("Add")) {
					file.setType(ChangeType.ADD);
					file.setFileName(str.get(1));
				}
				else if(str.get(0).equals("Delete")) {
					file.setType(ChangeType.DELETE);
					file.setFileName(str.get(1));
				}
				else {
					return "Unrecognised File type found";
				}
				pullRequestFileRepo.save(file);
			}
			
			
			ActivityDto dto1=new ActivityDto();
			dto1.setTitle("Created a pull request ");
			dto1.setDescription("Created a pull request between branch" + dto.getSourceBranch() + " and " + dto.getTargetBranch());
			activityService.Create(dto1);
			
			
			return "";
		} catch (Exception e) {
			return e.toString();
		}
	}
	
	public String Merge(Long id) {
		try {
			
			PullRequest pullRequest=pullRequestRepo.findById(id).orElseThrow();
			
			repository reposit=repositoryRepo.findById(pullRequest.getRepository().getId()).orElseThrow();
			
			Path sourceBranch=Paths.get(reposit.getPath(),pullRequest.getSourceBranch());
			
			Path targetBranch=Paths.get(reposit.getPath(),pullRequest.getTargetBranch());
			
			List<PullRequestFile> add=pullRequestFileRepo.findByPullRequestAndType(pullRequest, ChangeType.ADD);
			
			List<PullRequestFile> delete=pullRequestFileRepo.findByPullRequestAndType(pullRequest, ChangeType.DELETE);
			
			for (PullRequestFile file : add) {

			    Path sourceFile = sourceBranch.resolve(file.getFileName());
			    Path targetFile = targetBranch.resolve(file.getFileName());

			    Files.createDirectories(targetFile.getParent());

			    Files.copy(sourceFile, targetFile);
			}
			
			for (PullRequestFile file : delete) {

			    Path targetFile = targetBranch.resolve(file.getFileName());

			    Files.deleteIfExists(targetFile);
			}
			
			
			
			pullRequest.setStatus(PullRequestStatus.MERGED);
			
			ActivityDto dto=new ActivityDto();
			dto.setTitle("Merged branch "+pullRequest.getSourceBranch()+"and"+pullRequest.getTargetBranch());
			dto.setDescription("Merged branch" + pullRequest.getSourceBranch() + " and " + pullRequest.getTargetBranch());
			
			pullRequestRepo.save(pullRequest);
			
			activityService.Create(dto);
			
			return "";
		} catch (Exception e) {
			return e.toString();
		}
	}
	
}
