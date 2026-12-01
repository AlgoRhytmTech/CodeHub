package com.project.CodeHub.Branch.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.CodeHub.Branch.model.Branch;

public interface BranchRepo extends JpaRepository<Branch, Long> {

	boolean existsByRepository_IdAndBranchName(Long repositoryId, String branchName);
	
	List<Branch> findByRepository_Id(Long repositoryId);

	void deleteByRepository_Id(Long id);

	Branch findByBranchName(String branchName);

}
