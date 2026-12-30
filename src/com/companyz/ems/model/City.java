package com.companyz.ems.model;

/** One row of the cities table. */
public class City {
    private Integer cityId;
    private String name;

    public City() { }

    public City(Integer cityId, String name) {
        this.cityId = cityId;
        this.name = name;
    }

    public Integer getCityId() { return cityId; }
    public void setCityId(Integer cityId) { this.cityId = cityId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() { return name; }
}
