package com.example.demo.dao;

import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.demo.model.ProjectTool;

@Repository
public class ProjectToolDao {

	private final JdbcTemplate jdbcTemplate;

	public ProjectToolDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	////////////////////////// 選択 //////////////////////////

	// idで選択済みツール取得
	public List<ProjectTool> findById(String employeeId) {
		String sql = "SELECT * FROM projectTool WHERE employee_id = ?";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ProjectTool.class), employeeId);
	}

	// idとproject_number選択済みツール取得
	public List<ProjectTool> findById(String employeeId, int project_number) {
		String sql = "SELECT * FROM projectTool WHERE employee_id = ? AND project_number = ?";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ProjectTool.class), employeeId, project_number);
	}

	////////////////////////// 登録 //////////////////////////

	// 追加
	public void insertTools(String employeeId, int project_number, List<Integer> toolIds) {
		String sql = "INSERT INTO projectTool (employee_id, project_number, tool_id) VALUES (?, ?, ?)";
		for (int toolId : toolIds) {
			jdbcTemplate.update(sql, employeeId, project_number, toolId);
		}
	}

	////////////////////////// 更新 //////////////////////////

	//更新
	public void updateTools(String employeeId, int project_number, List<Integer> toolIds) {
		// 既存削除
		String deleteSql = "DELETE FROM projectToolr WHERE employee_id = ? AND project_number = ?";
		jdbcTemplate.update(deleteSql, employeeId, project_number);

		// 新規登録（選択したものだけ）
		String insertSql = "INSERT INTO projectTool (employee_id, tool_id) VALUES (?, ?)";
		for (int toolId : toolIds) {
			jdbcTemplate.update(insertSql, employeeId, toolId);
		}
	}

	////////////////////////// 削除 //////////////////////////

	// 削除
	public int delete(String employee_id, int project_number) {
		String sql = "DELETE FROM projectTool WHERE employee_id=? AND project_number = ?";
		return jdbcTemplate.update(sql, employee_id, project_number);
	}
}
