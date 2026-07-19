package com.caliper.risk.macro.repository;

import com.caliper.risk.macro.model.MacroSnapshot;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Primary
public class DatabaseMacroSnapshotRepository implements MacroSnapshotRepository {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseMacroSnapshotRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public MacroSnapshot findLatest() {
        String sql = """
                select
                    snapshot_date,
                    unemployment_rate,
                    gdp_growth_yoy,
                    inflation_yoy,
                    fed_funds_rate,
                    yield_curve_10y2y,
                    macro_score,
                    macro_regime,
                    macro_multiplier
                from analytics.fact_macro_snapshot
                order by macro_snapshot_id desc
                limit 1
                """;

        List<MacroSnapshot> snapshots = jdbcTemplate.query(
                sql,
                (resultSet, rowNumber) -> new MacroSnapshot(
                        resultSet.getString("snapshot_date"),
                        resultSet.getDouble("unemployment_rate"),
                        resultSet.getDouble("gdp_growth_yoy"),
                        resultSet.getDouble("inflation_yoy"),
                        resultSet.getDouble("fed_funds_rate"),
                        resultSet.getDouble("yield_curve_10y2y"),
                        resultSet.getDouble("macro_score"),
                        resultSet.getString("macro_regime"),
                        resultSet.getDouble("macro_multiplier")
                )
        );

        return snapshots.isEmpty() ? null : snapshots.get(0);
    }
}