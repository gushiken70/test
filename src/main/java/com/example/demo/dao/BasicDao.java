package com.example.demo.dao;
 
import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Basic;
 
@Repository
public class BasicDao {
 
	private final JdbcTemplate jdbcTemplate;
 
	public BasicDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}
 
	// 全件取得
	public List<Basic> findAll() {
		return jdbcTemplate.query(
				"SELECT * FROM Basic",
				new BeanPropertyRowMapper<>(Basic.class));
	}
 
	// ID指定で1件取得
	public Basic findById(String employee_id) {
		String sql = "SELECT * FROM Basic WHERE employee_id = ?";
		return jdbcTemplate.queryForObject(
				sql,
				new BeanPropertyRowMapper<>(Basic.class),
				employee_id);
	}
 
	// 追加
	public int insert(String employee_id, String projectType, String erole,
			String skill, int years) {
		String sql = "INSERT INTO Basic (employee_id, projectType,erole, skill, years) VALUES (?, ?, ?, ?, ?)";
		return jdbcTemplate.update(sql, employee_id, projectType, erole, skill, years);
	}
 
	// 更新
	public int update(String employee_id, String projectType, String erole,
			String skill, int years) {
		String sql = "UPDATE Basic SET projectType=?, erole=?,skill=?, years=? WHERE employee_id=?";
		return jdbcTemplate.update(sql, projectType, erole, skill, years, employee_id);
	}
 
}