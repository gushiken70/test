package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dao.SystemLogDao;
import com.example.demo.model.SystemLog;

@Service
public class systemLogService {

	private final SystemLogDao systemLogDao;

	public systemLogService(
			SystemLogDao systemLogDao) {	
		this.systemLogDao = systemLogDao;
	}
	
	/// パスワード忘れ是正措置 ///	
	// リセット申請表示
	public List<SystemLog> findPasswordResetLogs() {
		List<SystemLog> passwordLogs = systemLogDao.findPasswordResetLogs();
		return passwordLogs;
	}
	
	// パスワードリセット申請ログ
	public void insertPasswordResetLog(String name, String employee_id, String message) {
	systemLogDao.insertPasswordResetLog(name,employee_id,message);
	}
	
	// リセット後処理
	public void resetAfter(String employee_id) {
		int updated = systemLogDao.clearPasswordResetFlag(employee_id);
		if (updated > 0) {
		    System.out.println("リセット申請を完了しました");
		} else {
		    System.out.println("該当する申請がありません");
		}
		}
	
}
