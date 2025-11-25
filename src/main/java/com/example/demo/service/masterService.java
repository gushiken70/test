package com.example.demo.service;

import java.util.Date;

import jakarta.servlet.http.HttpSession;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dao.EmployeeDao;
import com.example.demo.dao.MasterDao;
import com.example.demo.form.MasterForm;
import com.example.demo.model.Master;

@Service
public class masterService {

	private final MasterDao masterDao;
	private final EmployeeDao employeeDao;
	private final systemLogService systemLogService;

	public masterService(
			MasterDao masterDao,
			EmployeeDao employeeDao,
			systemLogService systemLogService) {
		this.masterDao = masterDao;
		this.employeeDao = employeeDao;
		this.systemLogService = systemLogService;
	}

	////////////////////////// 管理者 ログイン //////////////////////////	

	/// 管理者 "ログイン" 処理 ///
	public String loginMaster(String master_id, String master_password, HttpSession session,
			Model model) {
		String url;
		try {
			Master master = masterDao.findById(master_id);

			// ハッシュ化実装前アカウントのハッシュ化
			if (master.getMaster_password().equals(master_password)) {
				// 初回ログイン時に自動でハッシュ化して更新
				String encoded = SecurityConfig.hashPassword(master_password);
				master.setMaster_password(encoded);
				masterDao.updatePassword(master);
			}
			// ハッシュ化して更新
			if (master != null && SecurityConfig.matches(master_password, master.getMaster_password())) {
				session.setAttribute("loginMaster", master);
				url = "redirect:/masters/all-list";
				return url;
			} else {
				model.addAttribute("error", "※IDまたはパスワードが違います");
				url = "masters/master";
				return url;
			}
		} catch (EmptyResultDataAccessException e) {
			model.addAttribute("error", "※IDまたはパスワードが違います");
			url = "masters/master";
			return url;
		}
	}

	////////////////////////// 社員アカウント管理機能 //////////////////////////	

	/// 社員登録フォーム表示 ///
	public String newForm(HttpSession session, Model model) {
		if (session.getAttribute("loginMaster") == null) {
			return "redirect:/masters/masterForm";
		}
		return "masters/new";
	}

	/// 管理者用  社員アカウント編集 ///
	public String employeeUpdateForMaster(
			String employee_id,
			String new_employee_id,
			String name,
			Date employee_join,
			Date Birthday,
			Model model, RedirectAttributes redirectAttributes,
			HttpSession session) {

		// 社員番号の入力チェック
		if (!new_employee_id.matches("^[A-Za-z0-9]+$")) {
			model.addAttribute("errorMessageForID", "※社員番号は半角英数字のみで入力してください");
			return "masters/employee-edit";
		} else if (!new_employee_id.matches("^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]+$")) {
			model.addAttribute("errorMessageForID", "※社員番号は英字と数字を両方含めてください");
			return "masters/employee-edit";
		} else if (new_employee_id.length() < 5 || new_employee_id.length() > 10) {
			model.addAttribute("errorMessageForID", "※社員番号は5〜10文字で入力してください");
			return "masters/employee-edit";
		}

		employeeDao.updateNoPassword(employee_id, new_employee_id, name, employee_join, Birthday);
		redirectAttributes.addAttribute("employee_id", new_employee_id);
		session.setAttribute("login", employeeDao.findById(new_employee_id));

		return "redirect:/employees/skillsheet/{employee_id}";
	}

	////////////////////////// 管理者アカウント管理機能 //////////////////////////	

	/// 管理者 "一覧" 表示 ///
	public String masterList(HttpSession session, Model model) {
		if (session.getAttribute("loginMaster") == null) {
			return "redirect:/masters/masterForm";
		}
		model.addAttribute("master", masterDao.findAll());
		return "masters/master-list";
	}

	/// 管理者 "登録"表示 ///
	public String masterInsert(HttpSession session, Model model) {
		if (session.getAttribute("loginMaster") == null) {
			return "redirect:/masters/masterForm";
		}
		model.addAttribute("master", new Master());
		return "masters/newmaster";
	}

	/**
	 * 管理者登録処理
	 * 画面遷移用に String を返す
	 */
	/// "管理者新規" 登録 ///
	public String registerMaster(MasterForm masterForm, String confirmPassword, Model model,
			RedirectAttributes redirectAttributes) {
		// 確認用パスワードチェック
		if (!masterForm.getMaster_password().equals(confirmPassword)) {
			model.addAttribute("passwordMismatch", true);
			return "masters/newmaster";
		}

		// DB登録
		try {
			// パスワードをハッシュ化して登録
			String hashedPassword = SecurityConfig.hashPassword(masterForm.getMaster_password());
			masterDao.insert(
					masterForm.getMaster_name(),
					masterForm.getMaster_id(),
					hashedPassword);
		} catch (DuplicateKeyException e) {
			model.addAttribute("errorMessage", "※ID " + masterForm.getMaster_id() + " は既に存在します。");
			return "masters/newmaster";
		}

		// 登録成功

		// リダイレクト先に一時的にデータを渡せる仕組み（Flashスコープ）
		redirectAttributes.addFlashAttribute("successMessage", "管理者の新規登録が完了しました。");

		return "redirect:/masters/all-list";
	}

	////////////////////////// ログ関連 //////////////////////////	

	/// パスワード忘れ是正措置 ///	
	// リセット申請表示
	public String passwordMaster(Model model) {
		model.addAttribute("passwordLogs", systemLogService.findPasswordResetLogs());
		return "/masters/password-logs.html";
	}

	// リセット処理
	public String passwordReset(String employee_id) {
		String resetPassword = employee_id;
		String hashedPassword = SecurityConfig.hashPassword(resetPassword);
		employeeDao.updatePasswordOnly(employee_id, hashedPassword);
		systemLogService.resetAfter(employee_id);
		return "redirect:/masters/passwordReset";
	}

	////////////////////////// 管理者 パスワード更新 //////////////////////////	

	/// 管理者 "編集" 画面表示 ///
	public String masterEdit(String id, Model model, HttpSession session) {
		if (session.getAttribute("loginMaster") == null) {
			return "redirect:/masters/masterForm";
		}
		model.addAttribute("id", id);
		model.addAttribute("master", session.getAttribute("loginMaster"));
		return "masters/master-edit"; // Thymeleafテンプレート
	}

	/// "管理者編集" ///
	public String updateMaster(String id, MasterForm masterForm, String old_master_password,
			String confirmPassword, HttpSession session, Model model) {

		// 現在のパスワードの入力チェック
		Master master = masterDao.findById(id);
		if (old_master_password.isEmpty() || old_master_password == null) {
			model.addAttribute("errorMessageForOldpassword", "※現在のパスワードを入力してください");
			return "masters/master-edit";
		} else if (!SecurityConfig.matches(old_master_password, master.getMaster_password())) {
			model.addAttribute("errorMessageForOldpassword", "※現在のパスワードが違います");
			return "masters/master-edit";
		}

		// 確認用パスワードチェック
		if (!masterForm.getMaster_password().equals(confirmPassword)) {
			model.addAttribute("passwordMismatch", true);
			return "masters/master-edit";
		}
		try {
			// パスワードをハッシュ化して登録
			String hashedPassword = SecurityConfig.hashPassword(masterForm.getMaster_password());
			masterDao.update(
					masterForm.getMaster_name(),
					masterForm.getMaster_id(),
					hashedPassword,
					id);
		} catch (DuplicateKeyException e) {
			model.addAttribute("errorMessage", "※ID " + masterForm.getMaster_id() + " は既に存在します。");
			return "masters/master-edit";
		}

		session.setAttribute("loginMaster", masterDao.findById(masterForm.getMaster_id()));

		return "redirect:/masters/all-list";
	}

	////////////////////////// その他 //////////////////////////	

	/// 管理者用 "管理者削除" 処理 ///
	/// 削除確認処理 ///
	public ResponseEntity<Boolean> masterDelete(String master_id, String delete_code,
			Model model, HttpSession session) {
		Master loginmaster = (Master) session.getAttribute("loginMaster");
		if ((delete_code.equals("1234") && !master_id.equals(loginmaster.getMaster_id()))) {
			masterDao.delete(master_id);
			return ResponseEntity.ok(true);
		} else {
			return ResponseEntity.ok(false);
		}
	}

}
