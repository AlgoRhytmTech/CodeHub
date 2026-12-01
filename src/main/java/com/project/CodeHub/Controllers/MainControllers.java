	package com.project.CodeHub.Controllers;
	
	import java.io.IOException;
	import java.nio.file.Files;
	import java.nio.file.Path;
	import java.nio.file.Paths;
	import java.util.ArrayList;
	import java.util.HashMap;
	import java.util.List;
	import java.util.Map;
	import java.util.stream.Stream;
	
	import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.stereotype.Controller;
	import org.springframework.ui.Model;
	import org.springframework.web.bind.annotation.GetMapping;
	import org.springframework.web.bind.annotation.PathVariable;
	import org.springframework.web.bind.annotation.RequestParam;

import com.project.CodeHub.Branch.model.Branch;
import com.project.CodeHub.Branch.repository.BranchRepo;
import com.project.CodeHub.Collaborator.Services.RepositoryAccessService;
import com.project.CodeHub.Collaborator.model.RepositoryCollaborator;
import com.project.CodeHub.Collaborator.repository.RepositoryCollaboratorRepo;
import com.project.CodeHub.PullRequest.model.PullRequest;
import com.project.CodeHub.PullRequest.model.PullRequest.PullRequestStatus;
import com.project.CodeHub.PullRequest.model.PullRequestFile;
import com.project.CodeHub.PullRequest.model.PullRequestFile.ChangeType;
import com.project.CodeHub.PullRequest.repository.PullRequestFileRepo;
import com.project.CodeHub.PullRequest.repository.PullRequestRepo;
import com.project.CodeHub.activity.Repository.ActivityRepo;
import com.project.CodeHub.activity.model.Activity;
import com.project.CodeHub.auth.model.Users;
import com.project.CodeHub.auth.repository.UserRepo;
import com.project.CodeHub.commit.dto.CommitResponseDto;
import com.project.CodeHub.commit.model.Commit;
import com.project.CodeHub.commit.repository.CommitRepo;
import com.project.CodeHub.repository.model.repository;
import com.project.CodeHub.repository.model.repository.IsVisible;
import com.project.CodeHub.repository.repository.repositoryRepo;
	
	import jakarta.servlet.http.HttpSession;
	
	@Controller
	public class MainControllers {
		@Autowired
		private HttpSession session;
		@Autowired
		private repositoryRepo repo;
		@Autowired
		private CommitRepo commitRepo;
		@Autowired
		private BranchRepo branchRepo;
		@Autowired
		private PullRequestRepo pullRequestRepo;
		@Autowired
		private PullRequestFileRepo pullRequestFileRepo;
		@Autowired
		private ActivityRepo activityRepo;
		@Autowired
		private UserRepo userRepo;
		@Autowired
		private RepositoryAccessService repositoryAccessService;
		@Autowired
		private RepositoryCollaboratorRepo collaboratorRepo;
			
		@GetMapping("/")
		public String home(Model model) {
			if(session.getAttribute("loggedInUser")!=null) {
				Users user=(Users) session.getAttribute("loggedInUser");
				List<repository> repositories=repo.findTop5ByOwnerOrderByCreatedAtDesc(user);
				List<PullRequest> pullRequests=pullRequestRepo.findTop5ByUserOrderByCreatedAtDesc(user);
				List<Activity> activities=activityRepo.findTop10ByUserOrderByTimeDesc(user);
				
				model.addAttribute("pullRequests", pullRequests);
				model.addAttribute("repositories", repositories);
				model.addAttribute("activities", activities);
			}
			return "Dashboard";
		}
		
		@GetMapping("/repositories")
		public String ShowRepositories(Model model) {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			List<repository> list=repo.findAllByOwner((Users)(session.getAttribute("loggedInUser")));
			model.addAttribute("list",list);
			return "repository/repositories";
		}
		
		@GetMapping("/repository/{id}")
		public String ShowRepo(
		        @PathVariable Long id,
		        @RequestParam(required = false, defaultValue = "main") String branch,
		        @RequestParam(required = false, defaultValue = "") String path,
		        Model model) throws IOException {
	
		   
	
		    repository reposit = repo.findById(id).orElse(null);
		    
		    if(reposit==null) {
		    	return "error/404";
		    }
		    
		    String access = repositoryAccessService.Access(reposit);
		    
		    if(access.equals("Not")) {
		    	return "error/404";
		    }
		    
		    model.addAttribute("access", access);
		    
		    List<Branch> branches = branchRepo.findByRepository_Id(id);
		    
		    Branch selectedBranch = branchRepo
		            .findByRepository_Id(id)
		            .stream()
		            .filter(b -> b.getBranchName().equals(branch))
		            .findFirst()
		            .orElseThrow();

		    Path repoPath = Paths.get(reposit.getPath(), branch)
		            .toAbsolutePath()
		            .normalize();

		    Path currentPath = repoPath;

		    if (!path.isBlank()) {
		        currentPath = repoPath.resolve(path).normalize();
		    }

		    if (!currentPath.startsWith(repoPath)) {
		        return "redirect:/repository/" + id;
		    }

		    // If selected path is a file
		    if (Files.isRegularFile(currentPath)) {

		        String code = Files.readString(currentPath);

		        model.addAttribute("fileName",
		                currentPath.getFileName().toString());

		        model.addAttribute("filePath", path);
		        model.addAttribute("code", code);
		        model.addAttribute("reposit", reposit);
		        

		        return "repository/file";
		    }

		   
		    List<Path> paths;

		    try (Stream<Path> stream = Files.list(currentPath)) {
		        paths = stream.sorted().toList();
		    }

		    List<Map<String, Object>> files = new java.util.ArrayList<>();

		    for (Path p : paths) {

		        Map<String, Object> item = new HashMap<>();

		        item.put("name", p.getFileName().toString());
		        item.put("directory", Files.isDirectory(p));

		        files.add(item);
		    }

		    model.addAttribute("files", files);
		    model.addAttribute("currentPath", path);
		    model.addAttribute("reposit", reposit);
		    model.addAttribute("branches", branches);
		    model.addAttribute("selectedBranch",branch);
		    

		    return "repository/repository";
		}
		
		@GetMapping("/code")
		public String ShowCode() {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			return "repository/code";
		}
		
		@GetMapping("/file")
		public String ShowFile() {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			return "repository/file";
		}
		
		@GetMapping("/commit/{id}")
		public String ShowCommit(@PathVariable Long id,Model model) {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			Commit commit=commitRepo.findById(id).orElseThrow();
			model.addAttribute("commit", commit);
			return "repository/commit";
		}
		
		@GetMapping("/commits/{id}")
		public String ShowCommits(@PathVariable Long id,Model model, @RequestParam(defaultValue = "main") String branch) {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			repository reposit=repo.findById(id).orElseThrow();
			List<Commit> commits=commitRepo.findByRepository_IdAndBranchNameOrderByCreatedAtDesc(id,branch);
			List<Branch> branches=branchRepo.findByRepository_Id(id);
			model.addAttribute("commits", commits);
			model.addAttribute("reposit", reposit);
			model.addAttribute("branches", branches);
			return "repository/commits";
		}
		
		@GetMapping("/branches/{id}")
		public String ShowBranches(@PathVariable Long id,Model model) {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			Users user=(Users) session.getAttribute("loggedInUser");
			repository reposit=repo.findById(id).orElseThrow();
			List<Branch> branches=branchRepo.findByRepository_Id(id);
			model.addAttribute("reposit", reposit);
			model.addAttribute("user", user);
			model.addAttribute("branches", branches);
			
			return "repository/branches";
		}
		@GetMapping("/branch/{id}")
		public String CreateBranch(@PathVariable Long id,Model model) {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			repository reposit=repo.findById(id).orElseThrow();
			model.addAttribute("reposit", reposit);
			return "repository/branch";
		}
		
		@GetMapping("/compare")
		public String ShowCompare() {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			return "repository/compare";
		}
		
		@GetMapping("/create")
		public String CreatePull(Model model) {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			Users user=(Users) session.getAttribute("loggedInUser");
			List<repository> reposit=repo.findAllByOwner(user);
			model.addAttribute("reposit", reposit);
			return "pullrequest/create";
		}
		@GetMapping("/pulls")
		public String ShowPulls(@RequestParam(required=false) String filter,Model model) {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			Users user=(Users) session.getAttribute("loggedInUser");
			List<PullRequest> pulls=new ArrayList<PullRequest>();
			System.err.print(filter);
			if(filter==null) {
				pulls=pullRequestRepo.findByUser(user);
			}
			
			else if(filter.equals(PullRequestStatus.OPEN.toString())) {
				pulls=pullRequestRepo.findByUserAndStatus(user,PullRequestStatus.OPEN);
			}
			else if(filter.equals(PullRequestStatus.CLOSED.toString())) {
				pulls=pullRequestRepo.findByUserAndStatus(user,PullRequestStatus.CLOSED);
			}
			else if(filter.equals(PullRequestStatus.MERGED.toString())) {
				pulls=pullRequestRepo.findByUserAndStatus(user,PullRequestStatus.MERGED);
			}
			
			model.addAttribute("pulls", pulls);
			return "pullrequest/list";
		}
		@GetMapping("/pull/{id}")
		public String ShowPull(@PathVariable Long id,Model model) {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			
			PullRequest pullRequest=pullRequestRepo.findById(id).orElseThrow();
			List<PullRequestFile> files=pullRequestFileRepo.findByPullRequest(pullRequest);
			List<PullRequestFile> adds=pullRequestFileRepo.findByPullRequestAndType(pullRequest,ChangeType.ADD);
			List<PullRequestFile> deletes=pullRequestFileRepo.findByPullRequestAndType(pullRequest,ChangeType.DELETE);
			model.addAttribute("files", files);
			model.addAttribute("pullRequest", pullRequest);
			model.addAttribute("deletes", deletes);
			model.addAttribute("adds", adds);
			return "pullrequest/view";
		}
		@GetMapping("/pull/merge/{id}")
		public String Createfiles(@PathVariable Long id,Model model) {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			
			PullRequest pullRequest=pullRequestRepo.findById(id).orElseThrow();
			List<PullRequestFile> files=pullRequestFileRepo.findByPullRequest(pullRequest);
			List<PullRequestFile> adds=pullRequestFileRepo.findByPullRequestAndType(pullRequest,ChangeType.ADD);
			List<PullRequestFile> deletes=pullRequestFileRepo.findByPullRequestAndType(pullRequest,ChangeType.DELETE);
			model.addAttribute("files", files);
			model.addAttribute("pullRequest", pullRequest);
			model.addAttribute("deletes", deletes);
			model.addAttribute("adds", adds);
			
			return "pullrequest/files";
		}
		
		@GetMapping("/profile")
		public String profile(Model model) {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			Users user=(Users) session.getAttribute("loggedInUser");
			List<repository> repositories=repo.findByOwner(user);
			List<Activity> activities=activityRepo.findTop10ByUserOrderByTimeDesc(user);
			model.addAttribute("repositories", repositories);
			model.addAttribute("activities", activities);
			return "profile/profile";
		}
		
		@GetMapping("/user/{name}")
		public String PublicProfile(Model model,@PathVariable String name) {
			if(!userRepo.existsByUserName(name)) {
				
			}
			Users user=userRepo.findByUserName(name);
			List<repository> repositories=repo.findByOwnerAndVisiblity(user,IsVisible.PUBLIC);
			List<Activity> activities=activityRepo.findTop10ByUserOrderByTimeDesc(user);
			model.addAttribute("activities", activities);
			model.addAttribute("repositories", repositories);
			model.addAttribute("user", user);
			return "profile/publicProfile";
		}
		
		@GetMapping("/setting")
		public String ShowSetting() {
			if(session.getAttribute("loggedInUser")==null) {
				return "redirect:/login";
			}
			return "profile/setting";
		}
		
		@GetMapping("/contributors/{id}")
		public String ShowError(Model model,@PathVariable Long id) {
			
			
			repository list=repo.findById(id).orElse(null);
			if(list==null) {
				return "error/404";
			}
			model.addAttribute("reposit", list);
			List<RepositoryCollaborator> collaborators=collaboratorRepo.findAllByRepo(list);
			
			model.addAttribute("collaborators", collaborators);
			
			return "repository/contributors";
		}
		
		
	}
