package com.caliper.risk.auth.repository;

import com.caliper.risk.auth.model.AppUser;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AppUserRepository {

    private final JdbcTemplate jdbcTemplate;

    public AppUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<AppUser> findByEmail(String email) {
        String sql = """
                select
                    user_id,
                    email,
                    password_hash,
                    role,
                    active
                from public.app_user
                where email = ?
                """;

        return jdbcTemplate.query(
                        sql,
                        (resultSet, rowNumber) -> new AppUser(
                                resultSet.getLong("user_id"),
                                resultSet.getString("email"),
                                resultSet.getString("password_hash"),
                                resultSet.getString("role"),
                                resultSet.getBoolean("active")
                        ),
                        email
                )
                .stream()
                .findFirst();
    }
}