package com.project.CodeHub.PullRequest.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.CodeHub.PullRequest.model.PullRequest;
import com.project.CodeHub.PullRequest.model.PullRequestFile;
import com.project.CodeHub.PullRequest.model.PullRequestFile.ChangeType;

public interface PullRequestFileRepo extends JpaRepository<PullRequestFile, Long> {

	List<PullRequestFile> findByPullRequest(PullRequest pullRequest);

	List<PullRequestFile> findByPullRequestAndType(PullRequest pullRequest, ChangeType o);

}
