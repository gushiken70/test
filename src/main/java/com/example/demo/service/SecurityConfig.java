package com.example.demo.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Spring Securityを導入する場合に必要なクラス
@Configuration
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
	    http
	        .authorizeHttpRequests(auth -> auth
	            // 公開してよいエンドポイント（誰でもアクセス可）
	            .requestMatchers("/masters", "/employees/login", "/masters/masterForm", "/masters/logout", "/masters/all-list", "/css/**", "/js/**", "/images/**").permitAll()

	            // 管理者専用
	            .requestMatchers("/masters/**").hasRole("ADMIN")

	            // 社員ログイン後のみアクセス可能
	            .requestMatchers("/employees/**", "/masters/print/skillsheet/**").hasAnyRole("EMPLOYEE", "ADMIN")

	            // その他は拒否
	            .anyRequest().denyAll()
	        )
	        // 自作ログイン機能を使うため、CSRFを無効化（必要に応じて）
	        .csrf(csrf -> csrf.disable())
	        // Spring Security 標準のログインフォームを無効化
	        .formLogin(login -> login.disable())
	        // Basic認証も使わない
	        .httpBasic(basic -> basic.disable());

	    return http.build();
	}
	
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // パスワードをハッシュ化
    public static String hashPassword(String plainPassword) {
        return encoder.encode(plainPassword);
    }

    // プレインパスワードをハッシュ化して比較
    public static boolean matches(String plainPassword, String hashedPassword) {
        return encoder.matches(plainPassword, hashedPassword);
    }
}
