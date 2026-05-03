package com.oa.user;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "123456";
        
        System.out.println("=== BCrypt 密码生成器 ===");
        System.out.println("原始密码: " + rawPassword);
        System.out.println();
        
        for (int i = 1; i <= 3; i++) {
            String encodedPassword = encoder.encode(rawPassword);
            System.out.println("--- 生成的密码哈希 " + i + " ---");
            System.out.println("哈希值: " + encodedPassword);
            System.out.println("长度: " + encodedPassword.length() + " (标准应为 60)");
            System.out.println("验证匹配: " + encoder.matches(rawPassword, encodedPassword));
            System.out.println();
        }
        
        System.out.println("=== 完成 ===");
        System.out.println();
        System.out.println("使用方法:");
        System.out.println("1. 复制上面任意一个生成的哈希值");
        System.out.println("2. 执行 SQL: UPDATE sys_user SET password = '{哈希值}' WHERE id IN (1, 2, 3);");
        System.out.println("3. 重启后端服务");
        System.out.println("4. 使用 admin/123456 登录测试");
    }
}
