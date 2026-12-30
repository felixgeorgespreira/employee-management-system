package com.companyz.ems.model;

/** An employee's address (addresses table, with city and state as lookups). */
public class Address {
    private String street;
    private City city;
    private State state;
    private String zip;

    public Address() { }

    public Address(String street, City city, State state, String zip) {
        this.street = street;
        this.city = city;
        this.state = state;
        this.zip = zip;
    }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public City getCity() { return city; }
    public void setCity(City city) { this.city = city; }
    public State getState() { return state; }
    public void setState(State state) { this.state = state; }
    public String getZip() { return zip; }
    public void setZip(String zip) { this.zip = zip; }

    @Override
    public String toString() {
        return street + ", " + (city == null ? "" : city.getName()) + ", "
                + (state == null ? "" : state.getAbbreviation()) + " " + zip;
    }
}
