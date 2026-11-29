package com.nexus.desktop.controller;

import com.nexus.desktop.model.AuthUser;
import com.nexus.desktop.model.Skill;
import com.nexus.desktop.service.SkillsCatalogueService;
import com.nexus.desktop.service.StudentService;
import com.nexus.desktop.util.AlertHelper;
import com.nexus.desktop.util.SessionManager;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;

import java.math.BigDecimal;
import java.util.*;

public class ProfileController {
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField rollField;
    @FXML private TextField phoneField;
    @FXML private ComboBox<String> branchCombo;
    @FXML private TextField cgpaField;
    @FXML private TextField gradYearField;
    @FXML private TextField collegeField;
    @FXML private FlowPane selectedSkillsPane;
    @FXML private FlowPane availableSkillsPane;
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Button saveButton;

    private final StudentService studentService = new StudentService();
    private final SkillsCatalogueService skillsService = new SkillsCatalogueService();
    private final Set<String> currentSkills = new LinkedHashSet<>();

    @FXML
    public void initialize() {
        if (progressIndicator != null) progressIndicator.setVisible(false);

        branchCombo.getItems().addAll(
                "Computer Science & Engineering",
                "Information Technology",
                "Electronics & Communication",
                "Mechanical Engineering",
                "Electrical Engineering",
                "Civil Engineering"
        );

        loadProfile();
        loadCatalogueSkills();
    }

    public void loadProfile() {
        AuthUser user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        nameField.setText(user.getName());
        emailField.setText(user.getEmail());
        rollField.setText(user.getRollNumber());
        phoneField.setText(user.getPhone());
        branchCombo.setValue(user.getBranch());
        cgpaField.setText(user.getCgpaFormatted());
        gradYearField.setText(String.valueOf(user.getGraduationYear()));
        collegeField.setText(user.getCollege());

        currentSkills.clear();
        if (user.getSkills() != null && !user.getSkills().isEmpty()) {
            currentSkills.addAll(user.getSkills());
        } else {
            currentSkills.addAll(List.of("Java", "Spring Boot", "MySQL", "REST APIs", "Git"));
        }
        renderSelectedSkills();
    }

    private void loadCatalogueSkills() {
        Task<List<Skill>> task = new Task<>() {
            @Override
            protected List<Skill> call() {
                return skillsService.getSkillsCatalogue();
            }
        };

        task.setOnSucceeded(e -> {
            List<Skill> catalogue = task.getValue();
            availableSkillsPane.getChildren().clear();
            if (catalogue != null) {
                for (Skill s : catalogue) {
                    Button chip = new Button("＋ " + s.getSkillName());
                    chip.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #1E293B; -fx-font-size: 11px; -fx-padding: 3 8 3 8; -fx-background-radius: 12px; -fx-cursor: hand;");
                    chip.setOnAction(ev -> {
                        currentSkills.add(s.getSkillName());
                        renderSelectedSkills();
                    });
                    availableSkillsPane.getChildren().add(chip);
                }
            }
        });

        new Thread(task, "load-skills-catalogue").start();
    }

    private void renderSelectedSkills() {
        selectedSkillsPane.getChildren().clear();
        for (String skill : currentSkills) {
            Button chip = new Button(skill + " ✕");
            chip.setStyle("-fx-background-color: #0F4A37; -fx-text-fill: #FFFFFF; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 12px; -fx-cursor: hand;");
            chip.setOnAction(e -> {
                currentSkills.remove(skill);
                renderSelectedSkills();
            });
            selectedSkillsPane.getChildren().add(chip);
        }
    }

    @FXML
    private void handleSave() {
        AuthUser user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        String name = nameField.getText() != null ? nameField.getText().trim() : "";
        String phone = phoneField.getText() != null ? phoneField.getText().trim() : "";
        String branch = branchCombo.getValue();
        String cgpaStr = cgpaField.getText() != null ? cgpaField.getText().trim() : "";
        String gradStr = gradYearField.getText() != null ? gradYearField.getText().trim() : "";
        String college = collegeField.getText() != null ? collegeField.getText().trim() : "";

        if (name.isEmpty()) {
            statusLabel.setText("Full name cannot be blank.");
            return;
        }

        BigDecimal cgpa;
        try {
            cgpa = new BigDecimal(cgpaStr);
            if (cgpa.compareTo(BigDecimal.ZERO) < 0 || cgpa.compareTo(new BigDecimal("10.0")) > 0) throw new Exception();
        } catch (Exception ex) {
            statusLabel.setText("CGPA must be between 0.0 and 10.0.");
            return;
        }

        saveButton.setDisable(true);
        if (progressIndicator != null) progressIndicator.setVisible(true);
        statusLabel.setText("Saving profile changes to Spring Boot...");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", name);
        payload.put("phone", phone);
        payload.put("branch", branch);
        payload.put("cgpa", cgpa);
        payload.put("graduationYear", Integer.parseInt(gradStr));
        payload.put("skills", new ArrayList<>(currentSkills));

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return studentService.updateStudentProfile(user.getId(), payload);
            }
        };

        task.setOnSucceeded(e -> {
            saveButton.setDisable(false);
            if (progressIndicator != null) progressIndicator.setVisible(false);

            // Update local user session
            user.setName(name);
            user.setPhone(phone);
            user.setBranch(branch);
            user.setCgpa(cgpa);
            user.setSkills(new ArrayList<>(currentSkills));
            user.setCollege(college);
            SessionManager.getInstance().setCurrentUser(user);

            statusLabel.setText("✓ Profile successfully updated and persisted!");
            AlertHelper.showInfo("Profile Updated", "Changes Saved", "Your candidate academic dossier was updated in the database.");
        });

        task.setOnFailed(e -> {
            saveButton.setDisable(false);
            if (progressIndicator != null) progressIndicator.setVisible(false);
            statusLabel.setText("Update failed: " + task.getException().getMessage());
            AlertHelper.showError("Save Error", "Could not save profile", task.getException().getMessage());
        });

        new Thread(task, "update-profile-thread").start();
    }
}
