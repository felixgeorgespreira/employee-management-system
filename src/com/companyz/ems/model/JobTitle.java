package com.companyz.ems.model;

/** One row of the job_titles table. */
public class JobTitle {
    private Integer jobTitleId;
    private String title;

    public JobTitle() { }

    public JobTitle(Integer jobTitleId, String title) {
        this.jobTitleId = jobTitleId;
        this.title = title;
    }

    public Integer getJobTitleId() { return jobTitleId; }
    public void setJobTitleId(Integer jobTitleId) { this.jobTitleId = jobTitleId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    @Override
    public String toString() { return title; }
}
