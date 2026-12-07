package com.example.devtrack.config;

import com.example.devtrack.entity.Issue;
import com.example.devtrack.entity.Project;
import com.example.devtrack.entity.User;
import com.example.devtrack.model.IssueStatus;
import com.example.devtrack.model.Priority;
import com.example.devtrack.model.Role;
import com.example.devtrack.repository.IssueRepository;
import com.example.devtrack.repository.ProjectRepository;
import com.example.devtrack.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final ProjectRepository projects;
    private final IssueRepository issues;
    private final PasswordEncoder encoder;
    private final String adminPassword;
    private final String developerPassword;
    private final String testerPassword;

    public DataSeeder(UserRepository users, ProjectRepository projects, IssueRepository issues, PasswordEncoder encoder,
                      @Value("${app.seed.admin-password}") String adminPassword,
                      @Value("${app.seed.developer-password}") String developerPassword,
                      @Value("${app.seed.tester-password}") String testerPassword) {
        this.users = users;
        this.projects = projects;
        this.issues = issues;
        this.encoder = encoder;
        this.adminPassword = adminPassword;
        this.developerPassword = developerPassword;
        this.testerPassword = testerPassword;
    }

    @Override
    public void run(String... args) {
        if (adminPassword.isBlank() || developerPassword.isBlank() || testerPassword.isBlank()) {
            throw new IllegalStateException(
                    "SEED_DATA requires SEED_ADMIN_PASSWORD, SEED_DEVELOPER_PASSWORD, and SEED_TESTER_PASSWORD.");
        }

        User admin = ensureUser("DevTrack Admin", "admin@devtrack.local", adminPassword, Role.ADMIN);
        User developer = ensureUser("Demo Developer", "developer@devtrack.local", developerPassword, Role.DEVELOPER);
        User tester = ensureUser("Demo Tester", "tester@devtrack.local", testerPassword, Role.TESTER);

        if (projects.count() == 0) {
            Project p = new Project();
            p.setName("DevTrack Platform");
            p.setDescription("Sample project seeded automatically for first-run demonstration.");
            p.setOwner(admin);
            projects.save(p);

            Issue i1 = new Issue();
            i1.setTitle("Verify JWT login flow");
            i1.setDescription("Validate login, token generation, protected endpoint access and expired-token handling.");
            i1.setPriority(Priority.HIGH);
            i1.setStatus(IssueStatus.IN_PROGRESS);
            i1.setProject(p);
            i1.setReporter(tester);
            i1.setAssignee(developer);
            issues.save(i1);

            Issue i2 = new Issue();
            i2.setTitle("Check dashboard status filters");
            i2.setDescription("Confirm OPEN, IN_PROGRESS, RESOLVED and CLOSED filters return correct paginated results.");
            i2.setPriority(Priority.MEDIUM);
            i2.setStatus(IssueStatus.OPEN);
            i2.setProject(p);
            i2.setReporter(tester);
            issues.save(i2);
        }
    }

    private User ensureUser(String name, String email, String password, Role role) {
        return users.findByEmailIgnoreCase(email).orElseGet(() ->
                users.save(new User(name, email, encoder.encode(password), role)));
    }
}
