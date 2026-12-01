package com.project.CodeHub.PullRequest.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.CodeHub.PullRequest.model.PullRequest;
import com.project.CodeHub.PullRequest.model.PullRequest.PullRequestStatus;
import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.repository.model.repository;

public interface PullRequestRepo extends JpaRepository<PullRequest, Long> {

	List<PullRequest> findByUser(Users user);

	List<PullRequest> findByUserAndStatus(Users user, PullRequestStatus open);

	List<PullRequest> findTop5ByUserOrderByCreatedAtDesc(Users user);

	List<PullRequest> findAllByRepository(repository reposit);

}
