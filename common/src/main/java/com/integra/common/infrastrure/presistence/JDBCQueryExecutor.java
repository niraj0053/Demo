package com.integra.common.infrastrure.presistence;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import com.integra.common.infrastrure.exception.customException.JDBCQueryExecutionException;

/**
 * JDBCUtils
 */
@Component
public class JDBCQueryExecutor {

    public JDBCQueryExecutor() {}

    public void save(
        NamedParameterJdbcTemplate jdbcTemplate,
        String sql,
        Map<String, Object> searchKeys,
        Map<String, Object> entity,
        String repositoryName
    ) {
        try {
            Map<String, Object> parameters = new HashMap<>();
            parameters.putAll(searchKeys);
            parameters.putAll(entity);

            jdbcTemplate.update(sql, parameters);
        } catch (DataAccessException ex) {
            throw new JDBCQueryExecutionException(
                ex.getMessage().toString()
            );
        }
    }

    public String find(
        NamedParameterJdbcTemplate jdbcTemplate,
        String sql,
        Map<String, Object> searchKeys,
        String repositoryName
    ) {
        try {
            return jdbcTemplate.queryForObject(sql, searchKeys, String.class);
        } catch (DataAccessException ex) {
            throw new JDBCQueryExecutionException(
                  ex.getMessage().toString()
            );
        }
    }

    public List<String> findAll(
        NamedParameterJdbcTemplate jdbcTemplate,
        String sql,
        Map<String, Object> searchKeys,
        String repositoryName
    ) {
        try {
            return jdbcTemplate.queryForList(sql, searchKeys, String.class);
        } catch (DataAccessException ex) {
            throw new JDBCQueryExecutionException(
                ex.getMessage().toString()
            );
        }
    }

    public Boolean exists(
        NamedParameterJdbcTemplate jdbcTemplate,
        String sql,
        Map<String, Object> searchKeys,
        String repositoryName
    ) {
        try {
            return jdbcTemplate.queryForObject(sql, searchKeys, Boolean.class);
        } catch (DataAccessException ex) {
            throw new JDBCQueryExecutionException(
                 ex.getMessage().toString()
            );
        }
    }
}
