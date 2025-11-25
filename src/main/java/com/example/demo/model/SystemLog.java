package com.example.demo.model;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class SystemLog {
	
	 	private Long id;                 // 通し番号
	    private LocalDateTime useDate;   // 操作日時
	    private String userName;         // 操作したユーザ名（例: admin）
	    private String message;          // ログメッセージ
	    private boolean passwordReset;   // パスワードリセット関連か
	    private boolean emergency;       // 緊急ログか
	    private String employee_id;       // 操作した社員のID（外部キー）
}