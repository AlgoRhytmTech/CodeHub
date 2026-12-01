package com.project.CodeHub.Branch.controller;


import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import com.project.CodeHub.Branch.Dto.BranchDto;
import com.project.CodeHub.Branch.Service.BranchService;
import com.project.CodeHub.Branch.model.Branch;
import com.project.CodeHub.Branch.repository.BranchRepo;
import com.project.CodeHub.repository.model.repository;
import com.project.CodeHub.repository.repository.repositoryRepo;

@RestController
@RequestMapping("/api/branch")
public class BranchController {
	
	@Autowired
	private BranchService branchService;
	@Autowired
	private BranchRepo branchRepo;
	@Autowired
	private repositoryRepo repositoryRepo;
	
	@PostMapping("/create")
	public String createBranch(@RequestParam String name,@RequestParam Long id) {
		BranchDto dto=new BranchDto();
		dto.setBranchName(name);
		dto.setRepositoryId(id);
		return branchService.Create(dto);
	}
	
	@GetMapping("/{id}")
	public List<Branch> showBranch(@PathVariable Long id) {
		List<Branch> branches=branchRepo.findByRepository_Id(id);
		return branches;
	}
	
	@GetMapping("/{id}/compare")
	public List<List<String>> showCompare(@PathVariable Long id,@RequestParam String source,@RequestParam String target){
		repository reposit = repositoryRepo.findById(id).orElseThrow();
		Path sourcePath = Paths.get(reposit.getPath(),source);
		Path targetPath = Paths.get(reposit.getPath(), target);
		
		return  branchService.Compare(sourcePath, targetPath);
	}
	
	@DeleteMapping("/deleteBranch/{id1}/{id2}")
	public String DeleteBranch(@PathVariable Long id1,@PathVariable Long id2) {
		BranchDto dto=new BranchDto();
		dto.setRepositoryId(id2);
		Branch branch=branchRepo.findById(id1).orElseThrow();
		dto.setBranchName(branch.getBranchName());
		return branchService.Delete(dto);
	}
	
}
