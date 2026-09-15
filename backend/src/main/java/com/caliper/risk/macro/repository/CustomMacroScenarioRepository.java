package com.caliper.risk.macro.repository;

import com.caliper.risk.macro.dto.MacroScenarioEditorRequest;
import com.caliper.risk.macro.model.CustomMacroScenario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class CustomMacroScenarioRepository {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insert;

    public CustomMacroScenarioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.insert = new SimpleJdbcInsert(jdbcTemplate)
                .withSchemaName("analytics")
                .withTableName("dim_macro_scenario")
                .usingColumns("scenario_name", "scenario_type", "owner_user_id", "unemployment_rate", "gdp_growth_yoy",
                        "inflation_yoy", "fed_funds_rate", "yield_curve_10y_2y", "macro_regime", "macro_multiplier")
                .usingGeneratedKeyColumns("scenario_id");
    }

    public List<CustomMacroScenario> findAll(String ownerEmail) {
        return jdbcTemplate.query(baseSelect() + " order by scenario.last_modified_at desc", this::map, ownerEmail);
    }

    public Optional<CustomMacroScenario> findById(long scenarioId, String ownerEmail) {
        return jdbcTemplate.query(baseSelect() + " and scenario.scenario_id = ?", this::map, ownerEmail, scenarioId).stream().findFirst();
    }

    public CustomMacroScenario create(MacroScenarioEditorRequest request, String ownerEmail, double macroMultiplier) {
        java.util.Map<String, Object> values = new java.util.HashMap<>();
        values.putAll(Map.of(
                "scenario_name", request.scenarioName().trim(),
                "scenario_type", "custom",
                "owner_user_id", ownerId(ownerEmail),
                "unemployment_rate", request.unemploymentRate(),
                "gdp_growth_yoy", request.gdpGrowthYoy(),
                "inflation_yoy", request.inflationYoy(),
                "fed_funds_rate", request.fedFundsRate(),
                "yield_curve_10y_2y", request.yieldCurve10y2y(),
                "macro_regime", request.macroRegime()
        ));
        values.put("macro_multiplier", macroMultiplier);
        Number key = insert.executeAndReturnKey(values);
        return findById(key.longValue(), ownerEmail).orElseThrow();
    }

    public Optional<CustomMacroScenario> update(long scenarioId, MacroScenarioEditorRequest request, String ownerEmail, double macroMultiplier) {
        int changed = jdbcTemplate.update("""
                update analytics.dim_macro_scenario scenario set
                    scenario_name = ?, unemployment_rate = ?, gdp_growth_yoy = ?, inflation_yoy = ?,
                    fed_funds_rate = ?, yield_curve_10y_2y = ?, macro_regime = ?, macro_multiplier = ?, last_modified_at = current_timestamp
                from public.app_user owner
                where scenario.owner_user_id = owner.user_id and owner.email = ? and scenario.scenario_id = ?
                """, request.scenarioName().trim(), request.unemploymentRate(), request.gdpGrowthYoy(), request.inflationYoy(),
                request.fedFundsRate(), request.yieldCurve10y2y(), request.macroRegime(), macroMultiplier, ownerEmail, scenarioId);
        return changed == 0 ? Optional.empty() : findById(scenarioId, ownerEmail);
    }

    public Optional<CustomMacroScenario> duplicate(long scenarioId, String ownerEmail, String duplicateName) {
        return findById(scenarioId, ownerEmail).map(source -> create(new MacroScenarioEditorRequest(
                duplicateName,
                source.unemploymentRate(),
                source.gdpGrowthYoy(),
                source.inflationYoy(),
                source.fedFundsRate(),
                source.yieldCurve10y2y(),
                source.macroRegime()
        ), ownerEmail, source.macroMultiplier()));
    }

    public boolean archive(long scenarioId, String ownerEmail) {
        return jdbcTemplate.update("""
                update analytics.dim_macro_scenario scenario
                set archived_at = current_timestamp, last_modified_at = current_timestamp
                from public.app_user owner
                where scenario.owner_user_id = owner.user_id and owner.email = ?
                  and scenario.scenario_id = ? and scenario.scenario_type = 'custom' and scenario.archived_at is null
                """, ownerEmail, scenarioId) == 1;
    }

    public boolean macroRegimeExists(String macroRegime) {
        Boolean exists = jdbcTemplate.queryForObject("select exists(select 1 from analytics.fact_macro_snapshot where macro_regime = ?)", Boolean.class, macroRegime);
        return Boolean.TRUE.equals(exists);
    }

    private long ownerId(String email) {
        return jdbcTemplate.queryForObject("select user_id from public.app_user where email = ? and active", Long.class, email);
    }

    private String baseSelect() {
        return """
                select scenario.scenario_id, scenario.scenario_name, scenario.unemployment_rate, scenario.gdp_growth_yoy,
                       scenario.inflation_yoy, scenario.fed_funds_rate, scenario.yield_curve_10y_2y,
                       scenario.macro_regime, scenario.macro_multiplier, scenario.last_modified_at
                from analytics.dim_macro_scenario scenario
                join public.app_user owner on owner.user_id = scenario.owner_user_id
                where scenario.scenario_type = 'custom' and scenario.archived_at is null and owner.email = ?
                """;
    }

    private CustomMacroScenario map(java.sql.ResultSet resultSet, int rowNumber) throws java.sql.SQLException {
        return new CustomMacroScenario(resultSet.getLong("scenario_id"), resultSet.getString("scenario_name"),
                resultSet.getDouble("unemployment_rate"), resultSet.getDouble("gdp_growth_yoy"), resultSet.getDouble("inflation_yoy"),
                resultSet.getDouble("fed_funds_rate"), resultSet.getDouble("yield_curve_10y_2y"), resultSet.getString("macro_regime"), resultSet.getDouble("macro_multiplier"),
                resultSet.getTimestamp("last_modified_at").toLocalDateTime());
    }
}
