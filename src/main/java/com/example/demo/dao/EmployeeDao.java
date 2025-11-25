package com.example.demo.dao;

import java.util.Date;
import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.demo.form.Search;
import com.example.demo.model.Employee;

@Repository
public class EmployeeDao {

	private final JdbcTemplate jdbcTemplate;

	public EmployeeDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	// 追加
	public int insert(String employee_id, String employee_password, String name, Date employee_join, Date Birthday) {
		String sql = "INSERT INTO employees (employee_id, employee_password, name, employee_join, Birthday) VALUES (?, ?, ?, ?, ?)";
		return jdbcTemplate.update(sql, employee_id, employee_password, name, employee_join, Birthday);
	}

	// 更新
	public int update(String employee_id, String new_employee_id, String employee_password, String name, Date employee_join, Date Birthday) {
		String sql = "UPDATE employees SET employee_id=?, employee_password=?, name=?, employee_join=?, Birthday=? WHERE employee_id=?";
		return jdbcTemplate.update(sql, new_employee_id, employee_password, name, employee_join, Birthday, employee_id);
	}

	// 更新（パスワード変更なし）
	public int updateNoPassword(String employee_id, String new_employee_id, String name, Date employee_join, Date Birthday) {
		String sql = "UPDATE employees SET employee_id=?, name=?, employee_join=?, Birthday=? WHERE employee_id=?";
		return jdbcTemplate.update(sql, new_employee_id, name, employee_join, Birthday, employee_id);
	}

	// 更新（パスワードのみ変更）
	public int updatePasswordOnly(String employee_id, String employee_password) {
		String sql = "UPDATE employees SET employee_password=? WHERE employee_id=?";
		return jdbcTemplate.update(sql, employee_password, employee_id);
	}
	
	////////////////////////// 社員管理 //////////////////////////

	// ID指定で1件取得
	public Employee findById(String employee_id) {
		String sql = "SELECT * FROM employees WHERE employee_id = ?";
		return jdbcTemplate.queryForObject(
				sql,
				new BeanPropertyRowMapper<>(Employee.class),
				employee_id);
	}

	// IDから1件取得
	public Search findByIdEandB(String employeeId) {
		String sql = "SELECT e.employee_id, e.name, b.projectType, b.erole, b.skill, b.years FROM employees e JOIN Basic b ON e.employee_id = b.employee_id WHERE e.employee_id = ?";
		return jdbcTemplate.queryForObject(
				sql,
				new BeanPropertyRowMapper<>(Search.class),
				employeeId);
	}

	// 社員と基本情報の全件取得
	public List<Search> findAllList() {
		return jdbcTemplate.query(
				"SELECT e.employee_id, e.name, b.projectType, b.erole, b.skill, b.years FROM employees e JOIN Basic b ON e.employee_id = b.employee_id WHERE trash=false;",
				new BeanPropertyRowMapper<>(Search.class));
	}

	////////////////////////// ゴミ箱管理 //////////////////////////

	//削除フラグを立てる
	public int deleteFlag(String employee_id) {
		String sql = "UPDATE employees SET trash=true WHERE employee_id=?";
		return jdbcTemplate.update(sql, employee_id);
	}

	// ゴミ箱の全件取得
	public List<Search> findAllTrash() {
		return jdbcTemplate.query(
				"SELECT e.employee_id, e.name, b.projectType, b.erole, b.skill, b.years FROM employees e JOIN Basic b ON e.employee_id = b.employee_id WHERE trash=true;",
				new BeanPropertyRowMapper<>(Search.class));
	}

	// ゴミ箱復元
	public int Restore(String employee_id) {
		String sql = "UPDATE employees SET trash=false WHERE employee_id=?";
		return jdbcTemplate.update(sql, employee_id);
	}

	// ゴミ箱から削除（アカウント完全削除）
	public int delete(String employee_id) {
		String sql = "DELETE FROM employees WHERE employee_id=?";
		return jdbcTemplate.update(sql, employee_id);
	}

	////////////////////////// 検索機能 //////////////////////////

	// 名前、ID どちらかにヒットするレコード
	public List<Search> searchByIdOrName(String query) {
		String sql = "SELECT e.employee_id, e.name, b.projectType, b.erole, b.skill, b.years FROM employees e JOIN Basic b ON e.employee_id = b.employee_id WHERE trash = false AND (e.employee_id LIKE ? OR e.name LIKE ?)";
		return jdbcTemplate.query(
				sql,
				new BeanPropertyRowMapper<>(Search.class),
				"%" + query + "%",
				"%" + query + "%");
	}

	// ゴミ箱用  名前、ID どちらかにヒットするレコード
	public List<Search> searchByIdOrNameINtrash(String query) {
		String sql = "SELECT e.employee_id, e.name, b.projectType, b.erole, b.skill, b.years FROM employees e JOIN Basic b ON e.employee_id = b.employee_id WHERE trash = true AND (e.employee_id LIKE ? OR e.name LIKE ?)";
		return jdbcTemplate.query(
				sql,
				new BeanPropertyRowMapper<>(Search.class),
				"%" + query + "%",
				"%" + query + "%");
	}
}