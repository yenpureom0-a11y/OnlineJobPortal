package com.jobportal.model;

public class JobSkill {
    private int job_skill_id;
    private int job_id;
    private int skill_id;

    public JobSkill(int job_id, int skill_id) {
        this.job_id = job_id;
        this.skill_id = skill_id;
    }

    public int getJob_skill_id() {
        return job_skill_id;
    }

    public void setJob_skill_id(int job_skill_id) {
        this.job_skill_id = job_skill_id;
    }

    public int getJob_id() {
        return job_id;
    }

    public void setJob_id(int job_id) {
        this.job_id = job_id;
    }

    public int getSkill_id() {
        return skill_id;
    }

    public void setSkill_id(int skill_id) {
        this.skill_id = skill_id;
    }

}