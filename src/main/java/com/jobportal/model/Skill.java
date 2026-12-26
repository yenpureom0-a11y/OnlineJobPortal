package com.jobportal.model;

public class Skill {
    private int skill_id;
    private String skill_name;
    private String description;

    public Skill(String skill_name, String description) {
        this.skill_name = skill_name;
        this.description = description;
    }

    public int getSkill_id() {
        return skill_id;
    }

    public void setSkill_id(int skill_id) {
        this.skill_id = skill_id;
    }

    public String getSkill_name() {
        return skill_name;
    }

    public void setSkill_name(String skill_name) {
        this.skill_name = skill_name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

}