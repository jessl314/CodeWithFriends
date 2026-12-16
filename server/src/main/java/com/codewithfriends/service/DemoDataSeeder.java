package com.codewithfriends.service;

import com.codewithfriends.entity.AppUser;
import com.codewithfriends.entity.Project;
import com.codewithfriends.entity.ProjectFile;
import com.codewithfriends.repository.AppUserRepository;
import com.codewithfriends.repository.ProjectFileRepository;
import com.codewithfriends.repository.ProjectRepository;
import com.codewithfriends.util.WorkspaceDefaults;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DemoDataSeeder {

    private final AppUserRepository users;
    private final ProjectRepository projects;
    private final ProjectFileRepository files;

    public DemoDataSeeder(
            AppUserRepository users,
            ProjectRepository projects,
            ProjectFileRepository files
    ) {
        this.users = users;
        this.projects = projects;
        this.files = files;
    }

    @PostConstruct
    @Transactional
    public void seed() {
        if (users.findByEmail("demo@codewithfriends.local").isPresent()) {
            return;
        }

        AppUser owner = new AppUser();
        owner.setEmail("demo@codewithfriends.local");
        owner = users.save(owner);

        Project project = new Project();
        project.setName("Demo");
        project.setOwner(owner);
        project = projects.save(project);

        for (String language : new String[] {"html", "css", "javascript"}) {
            ProjectFile file = new ProjectFile();
            file.setProject(project);
            file.setLanguage(language);
            file.setContent(WorkspaceDefaults.forType(language));
            files.save(file);
        }

        System.out.println("Seeded demo projectId=" + project.getId());
    }
}