package com.project.CodeHub.activity.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.CodeHub.activity.model.Activity;
import com.project.CodeHub.auth.model.Users;

public interface ActivityRepo extends JpaRepository<Activity, Long> {

	List<Activity> findByUser(Users user);

	List<Activity> findTop10ByUserOrderByTimeDesc(Users user);

}
