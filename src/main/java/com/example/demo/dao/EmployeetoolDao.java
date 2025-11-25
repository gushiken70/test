package com.example.demo.dao;

import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Employeetool;

@Repository
public class EmployeetoolDao {
	private final JdbcTemplate jdbcTemplate;

	public EmployeetoolDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	// idで選択済みツール取得
	public List<Employeetool> findById(String employeeId) {
		String sql = "SELECT * FROM employeetool WHERE employee_id = ?";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Employeetool.class), employeeId);
	}

	// 追加
	public void insertTools(String employeeId, List<Integer> toolIds) {
		String sql = "INSERT INTO employeetool (employee_id, tool_id) VALUES (?, ?)";
		for (int toolId : toolIds) {
			jdbcTemplate.update(sql, employeeId, toolId);
		}
	}

	//更新
	public void updateTools(String employeeId, List<Integer> toolIds) {
		// 既存削除
		String deleteSql = "DELETE FROM employeetool WHERE employee_id = ?";
		jdbcTemplate.update(deleteSql, employeeId);

		// 新規登録（選択したものだけ）
		String insertSql = "INSERT INTO employeetool (employee_id, tool_id) VALUES (?, ?)";
		for (int toolId : toolIds) {
			jdbcTemplate.update(insertSql, employeeId, toolId);
		}
	}

	// 削除
	public int delete(String employee_id) {
		String sql = "DELETE FROM employeetool WHERE employee_id=?";
		return jdbcTemplate.update(sql, employee_id);
	}
}
