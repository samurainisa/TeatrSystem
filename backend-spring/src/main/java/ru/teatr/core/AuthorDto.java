package ru.teatr.core;

import ru.teatr.config.AppProperties;

public class AuthorDto {
    private final String fullName;
    private final String group;
    private final String university;
    private final String contacts;
    private final String experience;
    private final String projectStarted;
    private final String projectFinished;

    public AuthorDto(AppProperties.Author a) {
        this.fullName = a.getFullName();
        this.group = a.getGroup();
        this.university = a.getUniversity();
        this.contacts = a.getContacts();
        this.experience = a.getExperience();
        this.projectStarted = a.getProjectStarted();
        this.projectFinished = a.getProjectFinished();
    }

    public String getFullName() {
        return fullName;
    }

    public String getGroup() {
        return group;
    }

    public String getUniversity() {
        return university;
    }

    public String getContacts() {
        return contacts;
    }

    public String getExperience() {
        return experience;
    }

    public String getProjectStarted() {
        return projectStarted;
    }

    public String getProjectFinished() {
        return projectFinished;
    }
}

