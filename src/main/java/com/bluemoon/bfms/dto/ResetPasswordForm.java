package com.bluemoon.bfms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** DTO quản trị viên cấp lại mật khẩu cho tài khoản BQT. */
public class ResetPasswordForm {
    @NotBlank(message = "Mật khẩu mới không được để trống.")
    @Size(min = 8, max = 72, message = "Mật khẩu mới phải có từ 8 đến 72 ký tự.")
    private String newPassword;

    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
