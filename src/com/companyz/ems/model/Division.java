package com.companyz.ems.model;

/** One row of the division table. */
public class Division {
    private Integer divisionId;
    private String name;

    public Division() { }

    public Division(Integer divisionId, String name) {
        this.divisionId = divisionId;
        this.name = name;
    }

    public Integer getDivisionId() { return divisionId; }
    public void setDivisionId(Integer divisionId) { this.divisionId = divisionId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() { return name; }
}
