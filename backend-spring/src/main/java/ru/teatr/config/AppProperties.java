package ru.teatr.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private final Cors cors = new Cors();
    private final Jwt jwt = new Jwt();
    private final Author author = new Author();
    private final Init init = new Init();

    public Cors getCors() {
        return cors;
    }

    public Jwt getJwt() {
        return jwt;
    }

    public Author getAuthor() {
        return author;
    }

    public Init getInit() {
        return init;
    }

    public static class Cors {
        private List<String> allowedOrigins = new ArrayList<>();

        public List<String> getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(List<String> allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }

    public static class Jwt {
        private String secret;
        private long accessMinutes;
        private long refreshDays;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getAccessMinutes() {
            return accessMinutes;
        }

        public void setAccessMinutes(long accessMinutes) {
            this.accessMinutes = accessMinutes;
        }

        public long getRefreshDays() {
            return refreshDays;
        }

        public void setRefreshDays(long refreshDays) {
            this.refreshDays = refreshDays;
        }
    }

    public static class Author {
        private String fullName;
        private String group;
        private String university;
        private String contacts;
        private String experience;
        private String projectStarted;
        private String projectFinished;

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getGroup() {
            return group;
        }

        public void setGroup(String group) {
            this.group = group;
        }

        public String getUniversity() {
            return university;
        }

        public void setUniversity(String university) {
            this.university = university;
        }

        public String getContacts() {
            return contacts;
        }

        public void setContacts(String contacts) {
            this.contacts = contacts;
        }

        public String getExperience() {
            return experience;
        }

        public void setExperience(String experience) {
            this.experience = experience;
        }

        public String getProjectStarted() {
            return projectStarted;
        }

        public void setProjectStarted(String projectStarted) {
            this.projectStarted = projectStarted;
        }

        public String getProjectFinished() {
            return projectFinished;
        }

        public void setProjectFinished(String projectFinished) {
            this.projectFinished = projectFinished;
        }
    }

    public static class Init {
        private boolean adminEnabled = true;
        private String adminUsername = "admin";
        private String adminPassword = "admin12345";

        public boolean isAdminEnabled() {
            return adminEnabled;
        }

        public void setAdminEnabled(boolean adminEnabled) {
            this.adminEnabled = adminEnabled;
        }

        public String getAdminUsername() {
            return adminUsername;
        }

        public void setAdminUsername(String adminUsername) {
            this.adminUsername = adminUsername;
        }

        public String getAdminPassword() {
            return adminPassword;
        }

        public void setAdminPassword(String adminPassword) {
            this.adminPassword = adminPassword;
        }
    }
}

