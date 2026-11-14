package com.example.cms.contact.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.cms.common.BusinessException;
import com.example.cms.common.ErrorCode;
import com.example.cms.common.PageResult;
import com.example.cms.common.query.PageQuery;
import com.example.cms.common.query.SortWhitelist;
import com.example.cms.contact.dto.ContactMessageDto;
import com.example.cms.contact.dto.ContactRequest;
import com.example.cms.contact.entity.ContactMessage;
import com.example.cms.contact.mapper.ContactMessageMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class ContactService {

    private static final String STATUS_NEW = "new";
    private static final String STATUS_HANDLED = "handled";

    private final ContactMessageMapper messageMapper;

    public ContactService(ContactMessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }

    @Transactional
    public Long submit(ContactRequest request) {
        ContactMessage message = new ContactMessage();
        message.setName(request.name().trim());
        message.setEmail(request.email().trim());
        message.setPhone(request.phone() == null || request.phone().isBlank() ? null : request.phone().trim());
        message.setContent(request.content().trim());
        // 同意留痕：只记录时间，不保存 IP / UA（手册 §6.4）
        message.setConsentAt(LocalDateTime.now(ZoneOffset.UTC));
        message.setStatus(STATUS_NEW);
        messageMapper.insert(message);
        return message.getId();
    }

    public PageResult<ContactMessageDto> list(PageQuery pageQuery, String status, String sort) {
        LambdaQueryWrapper<ContactMessage> query = Wrappers.lambdaQuery();
        if (status != null && !status.isBlank()) {
            query.eq(ContactMessage::getStatus, status);
        }
        query.last("ORDER BY " + SortWhitelist.toOrderBy(sort, "createdAt,desc"));
        Page<ContactMessage> page = messageMapper.selectPage(new Page<>(pageQuery.page(), pageQuery.size()), query);
        return new PageResult<>(page.getRecords().stream().map(ContactMessageDto::from).toList(),
                page.getTotal(), pageQuery.page(), pageQuery.size());
    }

    public ContactMessageDto get(Long id) {
        ContactMessage message = messageMapper.selectById(id);
        if (message == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "留言不存在");
        }
        return ContactMessageDto.from(message);
    }

    @Transactional
    public void markHandled(Long id, Long operatorId) {
        ContactMessage message = messageMapper.selectById(id);
        if (message == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "留言不存在");
        }
        message.setStatus(STATUS_HANDLED);
        message.setHandledBy(operatorId);
        message.setHandledAt(LocalDateTime.now(ZoneOffset.UTC));
        messageMapper.updateById(message);
    }
}
