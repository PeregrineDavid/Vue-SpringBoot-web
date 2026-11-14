package com.example.cms.contact.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 手册 §7.4 / §9：姓名 <= 50，内容 <= 2000，邮箱必填，电话选填，必须主动同意。
 * consent 用 @AssertTrue：前端绕过勾选直接调接口也会被拒（400）。
 */
public record ContactRequest(
        @NotBlank(message = "姓名不能为空")
        @Size(max = 50, message = "姓名过长")
        String name,

        @NotBlank(message = "邮箱不能为空")
        @Email(message = "邮箱格式不正确")
        @Size(max = 254, message = "邮箱过长")
        String email,

        @Size(max = 32, message = "电话过长")
        String phone,

        @NotBlank(message = "需求描述不能为空")
        @Size(max = 2000, message = "需求描述过长")
        String content,

        @AssertTrue(message = "需同意隐私政策后才能提交")
        boolean consent) {
}
