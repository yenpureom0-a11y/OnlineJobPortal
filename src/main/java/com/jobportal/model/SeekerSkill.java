package com.jobportal.model;

public class SeekerSkill {
    private int seeker_skill_id;
    private int seeker_id;
    private int skill_id;
    private String proficiency_level;

    public SeekerSkill(int seeker_id, int skill_id, String proficiency_level) {
        this.seeker_id = seeker_id;
        this.skill_id = skill_id;
        this.proficiency_level = proficiency_level;
    }

    public int getSeeker_skill_id() {
        return seeker_skill_id;
    }

    public void setSeeker_skill_id(int seeker_skill_id) {
        this.seeker_skill_id = seeker_skill_id;
    }

    public int getSeeker_id() {
        return seeker_id;
    }

    public void setSeeker_id(int seeker_id) {
        this.seeker_id = seeker_id;
    }

    public int getSkill_id() {
        return skill_id;
    }

    public void setSkill_id(int skill_id) {
        this.skill_id = skill_id;
    }

    public String getProficiency_level() {
        return proficiency_level;
    }

    public void setProficiency_level(String proficiency_level) {
        this.proficiency_level = proficiency_level;
    }

}