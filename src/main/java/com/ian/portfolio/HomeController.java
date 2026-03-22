package com.ian.portfolio;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.security.core.Authentication;
import jakarta.annotation.PostConstruct;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
public class HomeController {

    private final ProjectService projectService;
    private final AuditLogService auditLogService;
    private final UserService userService;
    private final EmailService emailService;


    public HomeController(ProjectService projectService,
                          AuditLogService auditLogService,
                          UserService userService,
                        EmailService emailService) {
        this.projectService = projectService;
        this.auditLogService = auditLogService;
        this.userService = userService;
        this.emailService = emailService;
    }

   @PostConstruct
public void loadSampleData() {
    if (projectService.getAllProjects().isEmpty()) {
        projectService.saveProject(new Project(
            "Portfolio Website",
            "A personal portfolio built with Spring Boot and Thymeleaf",
            "Java, Spring Boot, Thymeleaf"
        ));
        projectService.saveProject(new Project(
            "Student Grade Tracker",
            "A system to track and manage student grades",
            "Java, Spring Boot, MySQL"
        ));
    }

    if (!userService.usernameExists("ian")) {
        userService.registerUser("ian", "ian123");
    }

    User ian = userService.findByUsername("ian");
    if (!ian.getRole().equals("ROLE_ADMIN")) {
        ian.setRole("ROLE_ADMIN");
        userService.saveUser(ian);
    }
}

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("name", "Ian Njeru Kuria");
        model.addAttribute("role", "Java Backend Developer");
        model.addAttribute("skills", List.of("Java", "Spring Boot", "MySQL", "REST APIs"));
        return "index";
    }

    @GetMapping("/projects")
    public String projects(Model model, Authentication auth) {
        List<Project> projects = projectService.getAllProjects();
        model.addAttribute("projects", projects);
        if (auth != null) {
            boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            model.addAttribute("isAdmin", isAdmin);
            auditLogService.log(auth.getName(),
                "VIEW PROJECTS", "User viewed projects page");
        }
        return "projects";
    }
@GetMapping("/contact")
public String contact(Model model, Authentication auth) {
    model.addAttribute("location", "Nairobi, Kenya");
    model.addAttribute("responseTime", "Within 24 hours");
    model.addAttribute("availability", "Open to work");
    model.addAttribute("linkedin", "https://www.linkedin.com/in/ian-njeru-119162302/");

    if (auth != null) {
        model.addAttribute("loggedInUser", auth.getName());
        model.addAttribute("isOwner", auth.getName().equals("ian"));
        try {
            byte[] pic = userService.getProfilePicture(auth.getName());
            model.addAttribute("profilePicture", pic != null && pic.length > 0);
        } catch (Exception e) {
            model.addAttribute("profilePicture", false);
        }
    }
    return "contact";
}

@PostMapping("/contact/send")
public String sendMessage(@RequestParam String fromName,
                          @RequestParam String fromEmail,
                          @RequestParam String subject,
                          @RequestParam String message,
                          Model model) {
    if (fromName.trim().isEmpty() || fromEmail.trim().isEmpty() ||
        subject.trim().isEmpty() || message.trim().isEmpty()) {
        model.addAttribute("name", "Ian Njeru Kuria");
        model.addAttribute("phoneNumber", "0710393334");
        model.addAttribute("email", "njeruian52@gmail.com");
        model.addAttribute("error", "All fields are required!");
        return "contact";
    }
    try {
        emailService.sendContactEmail(fromName, fromEmail,
                                      subject, message);
        model.addAttribute("name", "Ian Njeru Kuria");
        model.addAttribute("phoneNumber", "0710393334");
        model.addAttribute("email", "njeruian52@gmail.com");
        model.addAttribute("success",
            "Message sent successfully! Ian will get back to you soon.");
    } catch (Exception e) {
        model.addAttribute("name", "Ian Njeru Kuria");
        model.addAttribute("phoneNumber", "0710393334");
        model.addAttribute("email", "njeruian52@gmail.com");
        model.addAttribute("error",
            "Failed to send message. Please try again.");
    }
    return "contact";
}

@PostMapping("/upload-picture")
public String uploadPicture(@RequestParam("picture") MultipartFile file,
                             Authentication auth) {
    try {
        userService.saveProfilePicture(auth.getName(), file.getBytes());
    } catch (Exception e) {
        e.printStackTrace();
    }
    return "redirect:/contact";
}

@GetMapping("/profile-picture/{username}")
@ResponseBody
public ResponseEntity<byte[]> getProfilePicture(
        @org.springframework.web.bind.annotation.PathVariable String username) {
    byte[] image = userService.getProfilePicture(username);
    if (image == null || image.length == 0) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok()
        .contentType(MediaType.IMAGE_JPEG)
        .body(image);
}

    @GetMapping("/projects/new")
    public String newProjectForm(Model model) {
        model.addAttribute("project", new Project());
        return "project-form";
    }

   @PostMapping("/projects/save")
public String saveProject(Project project, Authentication auth,
                          Model model) {
    if (project.getTitle() == null || project.getTitle().trim().isEmpty() ||
        project.getDescription() == null || project.getDescription().trim().isEmpty() ||
        project.getTechnology() == null || project.getTechnology().trim().isEmpty()) {
        model.addAttribute("error", "All fields are required!");
        model.addAttribute("project", project);
        return "project-form";
    }
    projectService.saveProject(project);
    auditLogService.log(auth.getName(),
        "ADD PROJECT", "Added project: " + project.getTitle());
    return "redirect:/projects";
}

    @GetMapping("/whoami")
    @ResponseBody
    public String whoami(Authentication auth) {
        if (auth == null) return "Not logged in";
        return "User: " + auth.getName() + " | Authorities: " + auth.getAuthorities();
    }

    @GetMapping("/setup-admin")
    @ResponseBody
    public String setupAdmin() {
        if (!userService.usernameExists("ian")) {
            userService.registerUser("ian", "password123");
        }
        User user = userService.findByUsername("ian");
        userService.resetPassword(user.getId(), "password123");
        return "Done! Try logging in with ian / password123";
    }
  @GetMapping("/about")
public String about(Model model) {
    model.addAttribute("name", "Ian Njeru Kuria");
    try {
        byte[] pic = userService.getProfilePicture("ian");
        model.addAttribute("profilePicture", pic != null && pic.length > 0);
    } catch (Exception e) {
        model.addAttribute("profilePicture", false);
    }
    return "about";
}



    //debugger
    @GetMapping("/reset-ian")
@ResponseBody
public String resetIan() {
    org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder = 
        new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
    String hash = encoder.encode("password123");
    
    User user = userService.findByUsername("ian");
    user.setPassword(hash);
    userService.resetPassword(user.getId(), "password123");
    
    return "New hash: " + hash + " | Login with ian / password123";
}


}