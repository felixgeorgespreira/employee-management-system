package com.companyz.ems.dao;

import com.companyz.ems.model.City;
import com.companyz.ems.model.Division;
import com.companyz.ems.model.JobTitle;
import com.companyz.ems.model.State;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of {@link LookupDAO} for MySQL. */
public class MySQLLookupDAO extends BaseDAO implements LookupDAO {

    public MySQLLookupDAO(ConnectionProvider connections) {
        super(connections);
    }

    @Override
    public List<JobTitle> findAllJobTitles() {
        List<JobTitle> list = new ArrayList<>();
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT job_title_id, job_title FROM job_titles ORDER BY job_title");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new JobTitle(rs.getInt(1), rs.getString(2)));
            }
        } catch (SQLException e) {
            throw failure("Loading job titles", e);
        }
        return list;
    }

    @Override
    public List<Division> findAllDivisions() {
        List<Division> list = new ArrayList<>();
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement("SELECT ID, Name FROM division ORDER BY Name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Division(rs.getInt(1), rs.getString(2)));
            }
        } catch (SQLException e) {
            throw failure("Loading divisions", e);
        }
        return list;
    }

    @Override
    public List<State> findAllStates() {
        List<State> list = new ArrayList<>();
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT stateID, state_abbr FROM states ORDER BY state_abbr");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new State(rs.getInt(1), rs.getString(2)));
            }
        } catch (SQLException e) {
            throw failure("Loading states", e);
        }
        return list;
    }

    @Override
    public List<City> findAllCities() {
        List<City> list = new ArrayList<>();
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT cityID, city_name FROM cities ORDER BY city_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new City(rs.getInt(1), rs.getString(2)));
            }
        } catch (SQLException e) {
            throw failure("Loading cities", e);
        }
        return list;
    }
}
