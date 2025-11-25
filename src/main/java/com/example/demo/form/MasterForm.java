 package com.example.demo.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class MasterForm {

	@NotBlank(message = "管理者名は必須です")
	private String master_name;

	@NotBlank(message = "IDは必須です")
	@Size(min = 5, max = 10, message = "※IDは5文字以上10文字以下で入力してください")
	@Pattern(regexp =  "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]*$", message = "※管理者IDは半角英数字で入力してください")
	private String master_id;
	
	@NotBlank(message = "パスワードは必須です")
	@Size(min = 8, max = 16, message = "※パスワードは8文字以上16文字以下で入力してください")
	@Pattern(regexp =  "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]*$", message = "※パスワードは半角英数字で入力してください")
	private String master_password;
}
