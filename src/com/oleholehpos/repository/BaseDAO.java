package com.oleholehpos.repository;

import java.sql.SQLException;
import java.util.List;

public interface BaseDAO<T> {
    boolean insert(T data) throws SQLException;
    boolean update(T data) throws SQLException;
    boolean delete(int id) throws SQLException;
    T findById(int id) throws SQLException;
    List<T> findAll() throws SQLException;
}