package com.example.demo.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.demo.model.SystemLog;

@Repository
public class SystemLogDao {

    private final JdbcTemplate jdbcTemplate;

    public SystemLogDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * パスワードリセット申請のログを登録
     */
    public void insertPasswordResetLog(String userName, String employeeId, String message) {
        String sql = "INSERT INTO system_log (use_date, user_name, message, password_reset, emergency, employee_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                LocalDateTime.now(),
                userName,
                message,
                true,   // password_reset = true
                false,  // emergency = false
                employeeId);
    }
    
    
    /**
     * パスワードリセット申請の一覧を取得
     */
    public List<SystemLog> findPasswordResetLogs() {
        String sql = "SELECT * FROM system_log WHERE password_reset = true ORDER BY use_date DESC";
        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(SystemLog.class)
        );
    }
    
    /**
     * パスワードリセット申請を完了（フラグを false に更新）
     */
    public int clearPasswordResetFlag(String employeeId) {
        String sql = "UPDATE system_log SET password_reset = false WHERE employee_id = ? AND password_reset = true";
        return jdbcTemplate.update(sql, employeeId);
    }
    
    

    /**
     * 重要設定変更（緊急）ログを登録
     */
    public void insertEmergencyLog(String userName, String employeeId, String message) {
        String sql = "INSERT INTO system_log (use_date, user_name, message, password_reset, emergency, employee_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                LocalDateTime.now(),
                userName,
                message,
                false,  // password_reset = false
                true,   // emergency = true
                employeeId);
    }

    /**
     * 指定月数より前のログを削除
     * 例：deleteOldLogs(6) → 6か月より前のログを削除
     */
    public int deleteOldLogs(int months) {
        String sql = "DELETE FROM system_log WHERE use_date < DATE_SUB(NOW(), INTERVAL ? MONTH)";
        return jdbcTemplate.update(sql, months);
    }

    /**
     * 指定月数以内のログを取得（新しい順）
     * 例：findRecentLogs(3) → 過去3か月以内のログを取得
     */
    public List<SystemLog> findRecentLogs(int months) {
        String sql = "SELECT * FROM system_log " +
                     "WHERE use_date >= DATE_SUB(NOW(), INTERVAL ? MONTH) " +
                     "ORDER BY use_date DESC";

        return jdbcTemplate.query(sql, this::mapRowToSystemLog, months);
    }

    /**
     * RowMapper的な内部変換（ラムダで代用）
     */
    private SystemLog mapRowToSystemLog(ResultSet rs, int rowNum) throws SQLException {
        SystemLog log = new SystemLog();
        log.setId(rs.getLong("id"));
        log.setUseDate(rs.getTimestamp("use_date").toLocalDateTime());
        log.setUserName(rs.getString("user_name"));
        log.setMessage(rs.getString("message"));
        log.setPasswordReset(rs.getBoolean("password_reset"));
        log.setEmergency(rs.getBoolean("emergency"));
        log.setEmployee_id(rs.getString("employee_id"));
        return log;
    }
}
