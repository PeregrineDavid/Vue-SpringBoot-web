package com.example.cms.contact.dto;

import com.example.cms.common.Masking;
import com.example.cms.contact.entity.ContactMessage;

import java.time.LocalDateTime;

/**
 * 后台列表与详情统一返回脱敏后的邮箱/电话（手册 §9）。
 * 当前版本不提供「查看完整信息」入口，避免引入尚未实现的操作日志。
 */
public record ContactMessageDto(Long id, String name, String email, String phone, String content,
                                LocalDateTime consentAt, String status, Long handledBy,
                                LocalDateTime handledAt, LocalDateTime createdAt) {

    public static ContactMessageDto from(ContactMessage message) {
        return new ContactMessageDto(
                message.getId(),
                message.getName(),
                Masking.email(message.getEmail()),
                Masking.phone(message.getPhone()),
                message.getContent(),
                message.getConsentAt(),
                message.getStatus(),
                message.getHandledBy(),
                message.getHandledAt(),
                message.getCreatedAt());
    }
}
