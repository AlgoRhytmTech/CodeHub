package com.project.CodeHub.repository.services;

import java.io.IOException; 
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.project.CodeHub.Branch.Dto.BranchDto;
import com.project.CodeHub.Branch.Service.BranchService;
import com.project.CodeHub.Branch.model.Branch;
import com.project.CodeHub.Branch.repository.BranchRepo;
import com.project.CodeHub.Collaborator.model.RepositoryCollaborator;
import com.project.CodeHub.Collaborator.model.RepositoryCollaborator.RepositoryPermission;
import com.project.CodeHub.Collaborator.repository.RepositoryCollaboratorRepo;
import com.project.CodeHub.activity.Dto.ActivityDto;
import com.project.CodeHub.activity.Services.ActivityService;
import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.commit.dto.CommitRequestDto;

import com.project.CodeHub.commit.repository.CommitRepo;
import com.project.CodeHub.commit.service.CommitService;
import com.project.CodeHub.repository.model.repository;
import com.project.CodeHub.repository.repository.repositoryRepo;

import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;

@Service
public class Reposervices {
	
	
	@Autowired
	private repositoryRepo repo;
	@Autowired
	private DirectoryService directoryService;
	@Autowired
	private HttpSession session;
	@Autowired
	private CommitService commitService;
	@Autowired
	private CommitRepo commitRepo;
	@Autowired
	private BranchService branchService;
	@Autowired
	private BranchRepo branchRepo;
	@Autowired
	private ActivityService activityService;
	@Autowired
	private RepositoryCollaboratorRepo collaboratorRepo;
	
	public String create(repository reposit) {
		if(repo.existsByNameAndOwner(reposit.getName(),reposit.getOwner())){
			return "Name not available";
		}
		reposit.setOwner((Users) session.getAttribute("loggedInUser"));
		reposit.setCreatedAt(LocalDateTime.now());
		repository savedRepo = repo.save(reposit);
        String path = directoryService.createRepositoryDirectory(savedRepo.getId());
        BranchDto dto=new BranchDto();
        dto.setBranchName("main");
        dto.setRepositoryId(savedRepo.getId());
        branchService.Create(dto);
        savedRepo.setPath(path);

        repo.save(savedRepo);
      
        ActivityDto dto1=new ActivityDto();
		dto1.setTitle("Created repository"+savedRepo.getName());
		dto1.setDescription("Created repository"+savedRepo.getName());
		activityService.Create(dto1);
		
		RepositoryCollaborator collaborator=new RepositoryCollaborator();
		collaborator.setRepo(savedRepo);
		collaborator.setUser((Users) session.getAttribute("loggedInUser"));
		collaborator.setType(RepositoryPermission.Write);
		collaborator.setCreatedAt(LocalDateTime.now());
		collaboratorRepo.save(collaborator);
		
		
        
        
		return "";
	}
	
	public String add(Long id,String currentPath,MultipartFile[] files,Long filesChanged,String branch) {
		try {
			if(!repo.existsById(id)) {
				return "Repository not found";
			}
			
			repository reposit=repo.findById(id).orElseThrow();
			Path repoPath = Paths.get(reposit.getPath(), branch);
			
			 Path currentDir = repoPath.resolve(currentPath).normalize();
			 
			for(MultipartFile file:files) {
				Path filePath=currentDir.resolve(file.getOriginalFilename());
				
				System.out.println("Repo path: " + repoPath);
				 System.out.println("Current path: " + currentPath);
	            System.out.println("File name: " + file.getOriginalFilename());
	            System.out.println("Target path: " + filePath);
				
				Files.createDirectories(filePath.getParent());
				file.transferTo(filePath);
			}
			
			CommitRequestDto dto=new CommitRequestDto();
			dto.setMessage("New files added");
			dto.setRepositoryId(reposit.getId());
			dto.setFilesChanged(filesChanged);
			dto.setChangeType("Add");
			dto.setChangePath(repoPath.toString());
			dto.setFoldersChanged((long) 0);
			dto.setBranchName(branch);
			
			commitService.createCommit(dto, (Users) session.getAttribute("loggedInUser"));
			
			 ActivityDto dto1=new ActivityDto();
			dto1.setTitle("Added files in  repository"+reposit.getName());
			dto1.setDescription("Added files in  repository"+reposit.getName());
			activityService.Create(dto1);
			
			
			return "";
		} catch (Exception e) {
			e.printStackTrace();
			return "Something went wrong";
		}
	}
	@Transactional
	public String delete(Long id) {
		try {
			if(!repo.existsById(id)) {
				return "Repository not found";
			}
			repository repository=repo.findById(id).orElseThrow();
			 List<Branch> branches=branchRepo.findByRepository_Id(id);
			 for(Branch b:branches) {
				 BranchDto dto=new BranchDto();
				 dto.setBranchName(b.getBranchName());
				 dto.setRepositoryId(id);
				 branchService.Delete(dto);
			 }
			 	ActivityDto dto1=new ActivityDto();
				dto1.setTitle("Deleted   repository"+repository.getName());
				dto1.setDescription("Deleted  repository"+repository.getName());
			 
		        commitRepo.deleteByRepository_Id(id);
		        repo.delete(repository);
		        activityService.Create(dto1);
		     
			return "";
		} catch (Exception e) {
			e.printStackTrace();
			return "Something went wrong";
		}
		
	}
	
	public String deletefile(Long id,String name,String currentPath,String branch) {
		if(!repo.existsById(id)) {
			return "Repository does not exist";
		}
		repository reposit=repo.findById(id).orElseThrow();
		Path path=Paths.get(reposit.getPath(),branch);
		System.err.println(id);
		System.err.println(name);
		System.err.println(path);
		
		Path targetPath = path
	            .resolve(currentPath)
	            .resolve(name)
	            .normalize();
		System.err.println(targetPath);
		try {
			Long countFiles=(long) 0;
			Long countFolder=(long) 0;
			
			if (Files.isDirectory(targetPath)) {

				try (Stream<Path> paths = Files.walk(targetPath)) {

			        List<Path> pathList = paths
			                .sorted(Comparator.reverseOrder())
			                .toList();

			        for (Path pat : pathList) {
			        	if(Files.isRegularFile(pat)) {
			        		countFiles++;
			        	}
			        	if(Files.isDirectory(pat)) {
			        		countFolder++;
			        	}
			            Files.delete(pat);
			        }
			    }
				CommitRequestDto dto=new CommitRequestDto();
				dto.setMessage("Deleted folder : "+name);
				dto.setRepositoryId(reposit.getId());
				dto.setChangeType("Delete");
				dto.setChangePath(targetPath.toString());
				dto.setFilesChanged(countFiles);
				dto.setFoldersChanged(countFolder+1);
				dto.setBranchName(branch);
				commitService.createCommit(dto, (Users) session.getAttribute("loggedInUser"));
				 ActivityDto dto1=new ActivityDto();
					dto1.setTitle("Deleted folder "+name);
					dto1.setDescription("Deleted folder "+name);
					activityService.Create(dto1);

	        } else {

	            Files.delete(targetPath);
	            CommitRequestDto dto=new CommitRequestDto();
				dto.setMessage("Deleted file : "+name);
				dto.setRepositoryId(reposit.getId());
				dto.setChangeType("Delete");
				dto.setChangePath(targetPath.toString());
				dto.setFilesChanged((long) 1);
				dto.setFoldersChanged((long)0);
				dto.setBranchName(branch);
				commitService.createCommit(dto, (Users) session.getAttribute("loggedInUser"));
				
				ActivityDto dto1=new ActivityDto();
				dto1.setTitle("Deleted folder "+name);
				dto1.setDescription("Deleted folder "+name);
				activityService.Create(dto1);

	        }
			 
			return "";

	    } catch (IOException e) {
	        return "Unable to delete file";
	    }
		
	}
	
}
