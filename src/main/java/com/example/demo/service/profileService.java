package com.example.demo.service;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dao.ProfileDao;
import com.example.demo.model.Profile;

@Service
public class profileService {

	private final ProfileDao profileDao;

	public profileService(
			ProfileDao profileDao) {
		this.profileDao = profileDao;
	}

	/// "プロフィール更新" 表示 ///
	public String profileForm(String employee_id, Model model) {

		model.addAttribute("employee", profileDao.findById(employee_id));
		return "employees/profile.html";
	}

	/// "プロフィール更新" 処理 ///
	public String profileUpdate(Model model, RedirectAttributes redirectAttributes,
			String employee_id,
			String special,
			String hobby,
			String pr) {
		// プロフィール更新
		profileDao.update(employee_id, special, hobby, pr);
		// リダイレクト先にemployee_idを渡す
		redirectAttributes.addAttribute("employee_id", employee_id);
		return "redirect:/employees/skillsheet/{employee_id}";
	}

	// スキルシート表示
	public void profileList(String employee_id, Model model) {
		try {
			model.addAttribute("profile", profileDao.findById(employee_id));
		} catch (EmptyResultDataAccessException e) {
			// 新規レコード作成
			String special = "";
			String hobby = "";
			String pr = "";
			profileDao.insert(employee_id, special, hobby, pr);
			model.addAttribute("profile", profileDao.findById(employee_id));
		}
	}

	// Excel用スキルシート表示
	public Profile profileListExcel(String employee_id) {
		Profile profile = null;
		try {
			profile = profileDao.findById(employee_id);

		} catch (EmptyResultDataAccessException e) {
			// 新規レコード作成
			String special = "";
			String hobby = "";
			String pr = "";
			profileDao.insert(employee_id, special, hobby, pr);
			profile = profileDao.findById(employee_id);
		}
		return profile;
	}

}
