package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dao.BasicDao;
import com.example.demo.dao.EmployeeDao;
import com.example.demo.form.Search;
import com.example.demo.model.Basic;
import com.example.demo.model.Employee;

@Service
public class employeeService {

	private final EmployeeDao employeeDao;
	private final toolService toolService;
	private final profileService profileService;
	private final BasicDao basicDao;
	private final systemLogService systemLogService;

	public employeeService(
			EmployeeDao employeeDao,
			toolService toolService,
			profileService profileService,
			BasicDao basicDao,
			systemLogService systemLogService) {
		this.employeeDao = employeeDao;
		this.toolService = toolService;
		this.profileService = profileService;
		this.basicDao = basicDao;
		this.systemLogService = systemLogService;
	}

	
	// スキルシート表示
	public void employeeBasic(String employee_id, Model model) {
		employeeData(employee_id, model);
		basicList(employee_id, model);
	}

	// 社員情報取得
	public void employeeData(String employee_id, Model model) {
		model.addAttribute("employee", employeeDao.findById(employee_id));
	}

	// 基本情報取得
	public void basicList(String employee_id, Model model) {
		try {
			model.addAttribute("Basics", basicDao.findById(employee_id));
		} catch (EmptyResultDataAccessException e) {
			// 新規レコード作成
			String projectType = "";
			String erole = "";
			String skill = "";
			int years = 0;
			basicDao.insert(employee_id, projectType, erole, skill, years);
			model.addAttribute("Basics", basicDao.findById(employee_id));
		}
	}

	////////////////////////// 管理者機能 //////////////////////////

	/// 社員 "アカウント登録" 処理 ///
	public String employeeRegister(
			Model model, RedirectAttributes redirectAttributes,
			String employee_id,
			String name,
			Date employye_join,
			Date Birthday) {

		try {
			// 社員番号の入力チェック
			if (!employee_id.matches("^[A-Za-z0-9]+$")) {
				model.addAttribute("errorMessage", "※社員番号は半角英数字のみで入力してください");
				return "masters/new";
			} else if (!employee_id.matches("^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]+$")) {
				model.addAttribute("errorMessage", "※社員番号は英字と数字を両方含めてください");
				return "masters/new";
			} else if (employee_id.length() < 5 || employee_id.length() > 10) {
				model.addAttribute("errorMessage", "※社員番号は5〜10文字で入力してください");
				return "masters/new";
			}

			// パスワードをハッシュ化して登録
			String hashedPassword = SecurityConfig.hashPassword(employee_id);
			employeeDao.insert(employee_id, hashedPassword, name, employye_join, Birthday);
			// 新規レコード作成
			String projectType = "";
			String erole = "";
			String skill = "";
			int years = 0;
			basicDao.insert(employee_id, projectType, erole, skill, years);
		} catch (DuplicateKeyException e) {
			model.addAttribute("errorMessage", "※社員ID " + employee_id + " は既に存在します。");
			return "masters/new";
		} catch (DataIntegrityViolationException e) {
			// 文字長オーバーやその他制約違反
			model.addAttribute("errorNameMessage", "※入力値がDB制約を超えています。文字数を確認してください。");
			return "masters/new";
		}

		return "redirect:/masters/all-list";
	}

	////////////////////////// ログイン //////////////////////////	

	// 社員ログイン処理
	public String employeeLogin(String employee_id, String employee_password, HttpSession session, Model model,
			RedirectAttributes redirectAttributes) {
		try {
			Employee employee = employeeDao.findById(employee_id);

			if (employee != null && SecurityConfig.matches(employee_password, employee.getEmployee_password())) {
				session.setAttribute("login", employee);

				redirectAttributes.addAttribute("employee_id", employee_id);
				
				
	            // ✅ Spring Security にも認証済みとして登録する
	            UserDetails userDetails = org.springframework.security.core.userdetails.User
	                    .withUsername(employee.getEmployee_id())
	                    .password(employee.getEmployee_password())  // 実際のパスワード（エンコード済み）
	                    .roles("EMPLOYEE") // 権限（ROLE_EMPLOYEEとして扱われる）
	                    .build();

	            UsernamePasswordAuthenticationToken authentication =
	                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
	            SecurityContextHolder.getContext().setAuthentication(authentication);
	            
	            
	            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
	                     SecurityContextHolder.getContext());
	            
				
				return "redirect:/employees/skillsheet/{employee_id}";
			} else {
				model.addAttribute("errorMessage", "※IDまたはパスワードが違います");
				return "/commons/top";
			}

		} catch (EmptyResultDataAccessException e) {
			model.addAttribute("errorMessage", "※IDまたはパスワードが違います");
			return "/commons/top";
		}
	}

	/// 社員一覧表示 ///
	public String employeeAllList(Model model, HttpSession session) {
		if (session.getAttribute("loginMaster") == null) {
			return "redirect:/masters/masterForm";
		}
		model.addAttribute("employees", employeeDao.findAllList());
		return "masters/all-list";
	}

	////////////////////////// パスワード //////////////////////////

	/// パスワード変更 ///
	public String employeeUpdate(
			String employee_id,
			String old_employee_password,
			String new_employee_password,
			String confirmPassword,
			Model model, RedirectAttributes redirectAttributes,
			HttpSession session) {

		// 現在のパスワードの入力チェック
		Employee employee = employeeDao.findById(employee_id);
		if (old_employee_password.isEmpty() || old_employee_password == null) {
			model.addAttribute("errorMessageForOldpassword", "※現在のパスワードを入力してください");
			return "employees/password";
		} else if (!SecurityConfig.matches(old_employee_password, employee.getEmployee_password())) {
			model.addAttribute("errorMessageForOldpassword", "※現在のパスワードが違います");
			return "employees/password";
		}

		// 新規パスワードの入力チェック
		if (new_employee_password.isEmpty() || new_employee_password == null) {
			model.addAttribute("errorMessage", "※新規パスワードを入力してください");
			model.addAttribute("employee", employeeDao.findById(employee_id));
			return "employees/password";
		} else if (!new_employee_password.matches("^[A-Za-z0-9]+$")) {
			model.addAttribute("errorMessage", "※パスワードは半角英数字のみで入力してください");
			model.addAttribute("employee", employeeDao.findById(employee_id));
			return "employees/password";
		} else if (!new_employee_password.matches("^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]+$")) {
			model.addAttribute("errorMessage", "※パスワードは英字と数字を両方含めてください");
			model.addAttribute("employee", employeeDao.findById(employee_id));
			return "employees/password";
		} else if (new_employee_password.length() < 8 || new_employee_password.length() > 16) {
			model.addAttribute("errorMessage", "※パスワードは8〜16文字で入力してください");
			model.addAttribute("employee", employeeDao.findById(employee_id));
			return "employees/password";
		}
		// 確認用パスワードチェック
		if (!new_employee_password.equals(confirmPassword)) {
			model.addAttribute("passwordMismatch", true);
			model.addAttribute("employee", employeeDao.findById(employee_id));
			return "employees/password";
		}
		// パスワードをハッシュ化して登録
		String hashedPassword = SecurityConfig.hashPassword(new_employee_password);
		employeeDao.updatePasswordOnly(employee_id, hashedPassword);
		redirectAttributes.addAttribute("employee_id", employee_id);
		session.setAttribute("login", employeeDao.findById(employee_id));

		return "redirect:/employees/skillsheet/{employee_id}";
	}

	/// パスワード忘れ是正措置 ///

	// パスワードリセット申請

		public ResponseEntity<Boolean> passwordReset(String employee_id) {
			try {
			Employee employee = employeeDao.findById(employee_id);
			String name = employee.getName();
			String message = "パスワードのリセットをお願いします";
			systemLogService.insertPasswordResetLog(name,employee_id,message);
			return ResponseEntity.ok(true);
			} catch (Exception e) {
			return ResponseEntity.ok(false);
			}
		}
		
	public void PasswordReset(Model model, RedirectAttributes redirectAttributes, String employee_id) {
		LocalDateTime date = LocalDateTime.now();
		String request = "パスワードのリセットをお願いします";
	}

	////////////////////////// 基本情報 //////////////////////////	

	/// 基本情報 更新フォーム表示 ///
	public String employeeEditForm(String employee_id, Model model) {
		model.addAttribute("employee", employeeDao.findByIdEandB(employee_id));
		return "employees/edit";
	}

	///基本情報 "更新" 処理 ///
	public String basicUpdate(
			Model model, RedirectAttributes redirectAttributes,
			String employee_id,
			String projectType,
			String erole,
			String skill,
			int years) {

		basicDao.update(employee_id, projectType, erole, skill, years);
		//redirectAttributes.addAttribute("employee_id", employee_id);
		return "redirect:/employees/skillsheet/{employee_id}";
	}

	////////////////////////// プロフィール //////////////////////////	

	/// "プロフィール更新" 表示 ///
	public String profileEditForm(String employee_id, Model model) {
		return profileService.profileForm(employee_id, model);
	}

	/// "プロフィール更新" 処理 ///
	public String profileUpdate(
			Model model,
			RedirectAttributes redirectAttributes,
			String employee_id, String special, String hobby, String pr) {
		return profileService.profileUpdate(model, redirectAttributes, employee_id, special, hobby, pr);
	}

	////////////////////////// ツール //////////////////////////	

	/// "利用ツール更新" 表示 ///
	public String toolEditForm(String employee_id, Model model) {

		// ツールマスターをカテゴリごとに取得
		toolService.toolMaster(model);

		model.addAttribute("employee", employee_id);

		// 社員情報から選択ツール取得
		List<Integer> selectedToolIds = toolService.filterByselectTool(employee_id);

		model.addAttribute("selectedTools", selectedToolIds);
		return "employees/tool"; // Thymeleaf のテンプレ
	}

	/// "利用ツール更新" 処理 ///
	public String toolsUpdate(Model model, RedirectAttributes redirectAttributes,
			String employee_id,
			List<Integer> toolIds) {

		// 選択ツールの登録
		toolService.toolsUpdate(employee_id, toolIds);

		// リダイレクト先にemployee_idを渡す
		redirectAttributes.addAttribute("employee_id", employee_id);
		return "redirect:/employees/skillsheet/{employee_id}";
	}

	////////////////////////// その他 //////////////////////////	

	/////////// エクセル出力用処理 ///////////

	// エクセル用社員情報取得
	public Employee employeeDataExcel(String employee_id) {
		Employee employee = employeeDao.findById(employee_id);
		return employee;
	}

	// エクセル用基本情報取得
	public Basic basicDataExcel(String employee_id) {
		Basic basic = basicDao.findById(employee_id);
		return basic;
	}

	/////////// 検索機能 ///////////

	// 検索機能
	public List<Search> ajaxSearch(String query) {
		if (query == null || query.isEmpty()) {
			return employeeDao.findAllList();
		}
		return employeeDao.searchByIdOrName(query);
	}

	// ゴミ箱検索機能
	public List<Search> trashSearch(String query) {
		if (query == null || query.isEmpty()) {
			return employeeDao.findAllTrash();
		}
		return employeeDao.searchByIdOrNameINtrash(query);
	}

	/////////// 削除 ///////////

	/// 管理者用 社員アカウント削除 ///
	public String deleteFlagMaster(String employee_id) {
		employeeDao.deleteFlag(employee_id);
		return "redirect:/masters/all-list";
	}

	/// 管理者用 "ゴミ箱社員削除" 処理 ///
	public ResponseEntity<Boolean> deleteMaster(String employee_id) {
		try {
			employeeDao.delete(employee_id);
			return ResponseEntity.ok(true);
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
		}
		//return "redirect:/employees/settings/trashSettings.html";
	}

	/// 削除社員一覧表示 ///
	public void employeeTrashList(Model model) {
		model.addAttribute("employees", employeeDao.findAllTrash());

	}

	/////////// ゴミ箱 ///////////

	// ゴミ箱復元
	public ResponseEntity<Boolean> restoreMaster(String employee_id) {
		employeeDao.Restore(employee_id);
		return ResponseEntity.ok(true);
	}

}