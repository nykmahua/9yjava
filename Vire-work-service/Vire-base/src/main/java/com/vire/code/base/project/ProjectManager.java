package com.vire.code.base.project;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class ProjectManager {

    @Resource
    private ProjectConfiguration config;

    public Project currentProject() {
        return Project.find(config.getName()).orElse(Project.PRODUCT);
    }

    public boolean matchCurrentProject(String name) {
        Project project = Project.find(name).orElse(null);
        return matchCurrentProject(project);
    }

    public boolean matchCurrentProject(Project project) {
        Project currentProject = currentProject();
        return currentProject == project;
    }
}
