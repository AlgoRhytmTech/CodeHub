package com.project.CodeHub.commit.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.project.CodeHub.commit.model.Commit;

public interface CommitRepo extends JpaRepository<Commit, Long> {

	Optional<Commit> findTopByRepository_IdOrderByCreatedAtDesc(long id);
	
	
	@Modifying
	@Query("delete from Commit c where c.repository.id = :id")
	void deleteByRepository_Id(@Param("id") Long id);



	List<Commit> findByRepository_IdAndBranchNameOrderByCreatedAtDesc(Long id,String branch);
	
	
}
