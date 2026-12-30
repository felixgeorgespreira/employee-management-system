package com.companyz.ems.model;

/** What to search for: a search type and the value typed by the user. */
public class SearchCriteria {
    private final SearchType type;
    private final String value;

    public SearchCriteria(SearchType type, String value) {
        this.type = type;
        this.value = value == null ? "" : value.trim();
    }

    public SearchType getType() { return type; }
    public String getValue() { return value; }
}
