package com.companyz.ems.model;

/** One row of the states table (2-letter abbreviation). */
public class State {
    private Integer stateId;
    private String abbreviation;

    public State() { }

    public State(Integer stateId, String abbreviation) {
        this.stateId = stateId;
        this.abbreviation = abbreviation;
    }

    public Integer getStateId() { return stateId; }
    public void setStateId(Integer stateId) { this.stateId = stateId; }
    public String getAbbreviation() { return abbreviation; }
    public void setAbbreviation(String abbreviation) { this.abbreviation = abbreviation; }

    @Override
    public String toString() { return abbreviation; }
}
