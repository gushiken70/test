package com.example.demo.dao;

import java.util.Date;
import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.demo.form.WorkProcessForm;
import com.example.demo.model.Project;

@Repository
public class ProjectDao {

	private final JdbcTemplate jdbcTemplate;

	public ProjectDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	////////////////////////// スキルシート表示 //////////////////////////

	// IDで複数件取得
	public List<Project> findById(String employeeId) {
		String sql = "SELECT * FROM project WHERE employee_id = ?";
		return jdbcTemplate.query(
				sql,
				new BeanPropertyRowMapper<>(Project.class),
				employeeId);
	}

	////////////////////////// プロジェクト登録 //////////////////////////
	
	// 追加
	public int insert(String employee_id, int project_number, String project_name, String project_work,
			Date project_starttime, Date project_finishtime, String project_erole, int project_member) {
		String sql = "INSERT INTO project (employee_id,project_number,project_name,project_work,project_starttime,project_finishtime,project_erole,project_member) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
		return jdbcTemplate.update(sql, employee_id, project_number, project_name, project_work, project_starttime,
				project_finishtime, project_erole, project_member);
	}
	

	////////////////////////// プロジェクト更新 //////////////////////////

	// IDとプロジェクトNo指定で1件取得
	public Project findByProjectNo(String employeeId, int project_number) {
		String sql = "SELECT * FROM project WHERE employee_id = ? AND project_number=?";
		return jdbcTemplate.queryForObject(
				sql,
				new BeanPropertyRowMapper<>(Project.class),
				employeeId, project_number);
	}

	// 更新
	public int update(String employee_id, int project_number, String project_name, String project_work,
			Date project_starttime, Date project_finishtime, String project_erole, int project_member,
			String project_achievement, int number) {
		String sql = "UPDATE project SET  project_number=? ,project_name=?,project_work=?,project_starttime=?,project_finishtime=?,project_erole=?,project_member=?,project_achievement=? WHERE employee_id=? AND project_number=?";
		return jdbcTemplate.update(sql, project_number, project_name, project_work, project_starttime,
				project_finishtime, project_erole, project_member, project_achievement, employee_id, number);
	}
	

	/// 作業工程の更新 ///
	public int updateProcess(
			String employee_id,
			int project_number,
			WorkProcessForm form) {
		    String requirement_analysis = form.getRequirement_analysis();
		    String basic_design = form.getBasic_design();
		    String detailed_design = form.getDetailed_design();
		    String programming_test = form.getProgramming_test();
		    String system_test = form.getSystem_test();
		    String operation_support = form.getOperation_support();
		    String infra_setup = form.getInfra_setup();
		    String management = form.getManagement();
		    String others = form.getOthers();
		String sql = "UPDATE project SET requirement_analysis=?, basic_design=?, detailed_design=?, programming_test=?, system_test=?, operation_support=?, infra_setup=?, management=?, others=? WHERE employee_id=? AND project_number=?";
		return jdbcTemplate.update(sql, requirement_analysis, basic_design, detailed_design, programming_test, system_test, operation_support, infra_setup, management, others, employee_id,project_number);
	}

	////////////////////////// プロジェクト削除 //////////////////////////

	// 削除
	public int delete(String employee_id, int project_number) {
		String sql = "DELETE FROM project WHERE employee_id=? AND project_number=?";
		return jdbcTemplate.update(sql, employee_id, project_number);
	}

}
