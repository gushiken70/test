package com.example.demo.dao;

import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.demo.model.ProjectTech;
import com.example.demo.model.Tech;

@Repository
public class ProjectTechDao {
	private final JdbcTemplate jdbcTemplate;

	public ProjectTechDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}
	
	////////////////////////// 選択 //////////////////////////

	// idで選択済みツール取得
	public List<ProjectTech> findById(String employeeId) {
		String sql = "SELECT * FROM project_tech WHERE employee_id = ?";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ProjectTech.class), employeeId);
	}

	// idとproject_numberで選択済みツール取得
	public List<ProjectTech> findById(String employeeId, int project_number) {
		String sql = "SELECT * FROM project_tech WHERE employee_id = ? AND project_number = ?";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ProjectTech.class), employeeId, project_number);
	}
	
	// tech_idから開発環境の利用期間（months_used）を取得
	public int findUsedMonths(String employeeId, int project_number, int tech_id) {
		String sql = "SELECT months_used FROM project_tech WHERE employee_id=? AND project_number=? AND tech_id=?";

		Integer monthsUsed = jdbcTemplate.queryForObject(sql, Integer.class, employeeId, project_number, tech_id);
		return monthsUsed != null ? monthsUsed : 0;
	}

	// employee_idとcategoryを指定して、tech_id / tech_name / months_used(合計値)のデータを複数のテーブルから抽出
	public List<Tech> findTechData(String employeeId, String category) {
		String sql = "SELECT project_tech.tech_id, tech_name, SUM(months_used) AS months_used " +
				"FROM project_tech " +
				"JOIN tech_master ON project_tech.tech_id = tech_master.tech_id " +
				"WHERE employee_id = ? AND category = ? AND tech_master.display = true " +
				"GROUP BY tech_id, tech_name";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Tech.class), employeeId, category);
	}
	
	
	////////////////////////// 登録 //////////////////////////
	
	// 追加
	public void insertTechs(String employeeId, int project_number, List<Integer> techIds, List<Integer> usedMonths) {

		String sql = "INSERT INTO project_tech (employee_id, project_number, tech_id, months_used) VALUES (?, ?, ?, ?)";

		for (int i = 0; i < techIds.size(); i++) {
			Integer techId = techIds.get(i);
			Integer months = usedMonths.get(i);

			if (techId != null && months != null) {
				jdbcTemplate.update(sql, employeeId, project_number, techId, months);
			}
		}
	}
	

	////////////////////////// 更新 //////////////////////////

	//更新
	public void updateTechs(String employeeId, int project_number, List<Integer> techIds, List<Integer> usedMonths) {
		// 既存削除

		String deleteSql = "DELETE FROM project_tech WHERE employee_id = ? AND project_number = ?";
		jdbcTemplate.update(deleteSql, employeeId, project_number);
		if (techIds != null) {
			// 新規登録（選択したものだけ）
			String insertSql = "INSERT INTO project_tech (employee_id, project_number, tech_id, months_used) VALUES (?, ?, ?, ?)";

			for (int i = 0; i < techIds.size(); i++) {
				Integer techId = techIds.get(i);
				Integer months = usedMonths.get(i);

				if (techId != null && months != null) {
					jdbcTemplate.update(insertSql, employeeId, project_number, techId, months);
				}
			}
		}
	}
	
	////////////////////////// 削除 //////////////////////////

	// 削除
	public int delete(String employee_id, int project_number) {
		String sql = "DELETE FROM project_tech WHERE employee_id=? AND project_number = ?";
		return jdbcTemplate.update(sql, employee_id, project_number);
	}


}
