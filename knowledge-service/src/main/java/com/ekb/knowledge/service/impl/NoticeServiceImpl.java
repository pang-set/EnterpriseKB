package com.ekb.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ekb.common.result.PageResult;
import com.ekb.common.security.UserContextHolder;
import com.ekb.knowledge.dto.NoticeDTO;
import com.ekb.knowledge.entity.Notice;
import com.ekb.knowledge.mapper.NoticeMapper;
import com.ekb.knowledge.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NoticeServiceImpl implements NoticeService {

    private final NoticeMapper noticeMapper;

    @Override
    public Long send(Notice notice) {
        notice.setIsRead(0);
        if (notice.getCreatedAt() == null) {
            notice.setCreatedAt(LocalDateTime.now());
        }
        noticeMapper.insert(notice);
        return notice.getId();
    }

    @Override
    public PageResult<NoticeDTO> pageCurrentUser(int pageNum, int pageSize) {
        Long userId = UserContextHolder.currentUserId();
        Page<Notice> page = noticeMapper.selectPage(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Notice>()
                        .eq(Notice::getUserId, userId)
                        .orderByDesc(Notice::getCreatedAt));
        var records = page.getRecords().stream().map(n -> {
            NoticeDTO dto = new NoticeDTO();
            BeanUtils.copyProperties(n, dto);
            return dto;
        }).toList();
        return PageResult.of(page.getTotal(), records);
    }

    @Override
    public void markRead(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            return;
        }
        Long userId = UserContextHolder.currentUserId();
        if (!notice.getUserId().equals(userId)) {
            throw new com.ekb.common.exception.BizException(com.ekb.common.result.ResultCode.FORBIDDEN);
        }
        Notice update = new Notice();
        update.setId(id);
        update.setIsRead(1);
        noticeMapper.updateById(update);
    }

    @Override
    public int unreadCount() {
        Long userId = UserContextHolder.currentUserId();
        Long count = noticeMapper.selectCount(
                new LambdaQueryWrapper<Notice>()
                        .eq(Notice::getUserId, userId)
                        .eq(Notice::getIsRead, 0));
        return count.intValue();
    }
}
