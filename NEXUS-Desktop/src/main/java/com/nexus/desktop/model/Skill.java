package com.nexus.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Skill implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String skillName;
    private String category;

    public Skill() {}

    public Skill(int id, String skillName, String category) {
        this.id = id;
        this.skillName = skillName;
        this.category = category;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getSkillName() { return skillName != null ? skillName : ""; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public String getCategory() { return category != null ? category : "General"; }
    public void setCategory(String category) { this.category = category; }

    @Override
    public String toString() {
        return getSkillName();
    }
}
