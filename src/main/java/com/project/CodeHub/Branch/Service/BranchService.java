package com.project.CodeHub.Branch.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.CodeHub.Branch.Dto.BranchDto;
import com.project.CodeHub.Branch.model.Branch;
import com.project.CodeHub.Branch.repository.BranchRepo;
import com.project.CodeHub.activity.Dto.ActivityDto;
import com.project.CodeHub.activity.Services.ActivityService;
import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.repository.model.repository;
import com.project.CodeHub.repository.repository.repositoryRepo;
import com.project.CodeHub.repository.services.DirectoryService;

import jakarta.servlet.http.HttpSession;

@Service
public class BranchService {
	@Autowired
	private HttpSession session;
	@Autowired
	private repositoryRepo repositoryRepo;
	@Autowired
	private BranchRepo branchRepo;
	@Autowired
	private DirectoryService directoryService;
	@Autowired
	private ActivityService activityService;

	public String Create(BranchDto branchDto){
		try {
			Users user=(Users) session.getAttribute("loggedInUser");
			repository reposit=repositoryRepo.findById(branchDto.getRepositoryId()).orElseThrow();
			if(branchRepo.existsByRepository_IdAndBranchName(reposit.getId(),branchDto.getBranchName())) {
				return "Branch name already exist";
			}
			
			Branch branch=new Branch();
			branch.setBranchName(branchDto.getBranchName());
			branch.setCreatedAt(LocalDateTime.now());
			branch.setRepository(reposit);
			branch.setUser(user);
			
			ActivityDto dto=new ActivityDto();
			dto.setTitle("Create branch "+branchDto.getBranchName());
			dto.setDescription("Created a new Branch "+branchDto.getBranchName()+" .");
			
			
			branchRepo.save(branch);
			directoryService.createBranchDirectory(reposit.getId(), branchDto.getBranchName());
			activityService.Create(dto);
			
			return "";

		} catch (Exception e) {
			return e.toString();
		}
	}
	
	public List<List<String>> Compare(Path source,Path target) {
		
		try {
			
			List<Path> sourceFiles = Files.walk(source)
			        .filter(Files::isRegularFile)
			        .toList();
			
			List<Path> targetFiles = Files.walk(target)
			        .filter(Files::isRegularFile)
			        .toList();
			
			List<String> sourcePaths = new ArrayList<>();
			List<String> targetPaths = new ArrayList<>();
			
			for(Path file : sourceFiles) {
			    Path relativePath = source.relativize(file);
			    sourcePaths.add(relativePath.toString());
			}
			
			for(Path file : targetFiles) {
			    Path relativePath = target.relativize(file);
			    targetPaths.add(relativePath.toString());
			}
			
			List<List<String>> comp = new ArrayList<>();

			for(String file : sourcePaths) {
			    if(!targetPaths.contains(file)) {
			    	List<String> index=new ArrayList<String>();
			    	index.add("Add");
			    	index.add(file);
			        comp.add(index);
			    }
			}

			for(String file : targetPaths) {
			    if(!sourcePaths.contains(file)) {
			    	List<String> index=new ArrayList<String>();
			    	index.add("Delete");
			    	index.add(file);
			        comp.add(index);
			    }
			}
			
			return comp;
			
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList<>();
		}
		
	}
	
	public String Delete(BranchDto dto) {
		try {
			
			repository reposit=repositoryRepo.findById(dto.getRepositoryId()).orElseThrow();
			Branch branch=branchRepo.findByBranchName(dto.getBranchName());
			
			Path path=Paths.get(reposit.getPath(),branch.getBranchName());
			
			 if (Files.exists(path)) {

		            Files.walk(path)
		                    .sorted(Comparator.reverseOrder())
		                    .forEach(p -> {
		                        try {
		                            Files.delete(p);
		                        } catch (IOException e) {
		                            throw new RuntimeException(e);
		                        }
		                    });
		        }
			 
			 	ActivityDto dto1=new ActivityDto();
				dto1.setTitle("Deleted branch "+dto.getBranchName());
				dto1.setDescription("Deleted Branch "+dto.getBranchName()+" .");
				
		        branchRepo.delete(branch);
		        activityService.Create(dto1);
			
			return "";
		} catch (Exception e) {
			return e.toString();
		}
	}
	
}
