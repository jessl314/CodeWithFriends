package com.codewithfriends.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "files")
public class ProjectFile {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String language;

    @Column(columnDefinition = "TEXT")
    private String content;

    // many projects -> one owner relationship, a project with no owner is not allowed
    @ManyToOne(optional = false)
    @JoinColumn(name = "project_id")
    private Project project;

    public ProjectFile() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }
}
