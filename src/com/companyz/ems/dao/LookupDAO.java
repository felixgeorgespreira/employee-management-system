package com.companyz.ems.dao;

import com.companyz.ems.model.City;
import com.companyz.ems.model.Division;
import com.companyz.ems.model.JobTitle;
import com.companyz.ems.model.State;

import java.util.List;

/** Read-only lists used to fill the drop-downs on the forms. */
public interface LookupDAO {
    List<JobTitle> findAllJobTitles();

    List<Division> findAllDivisions();

    List<State> findAllStates();

    List<City> findAllCities();
}
