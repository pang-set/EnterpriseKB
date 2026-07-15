package com.ekb.knowledge.service;

import com.ekb.common.result.PageResult;
import com.ekb.knowledge.dto.NoticeDTO;
import com.ekb.knowledge.entity.Notice;

/**
 * 通知服务
 */
public interface NoticeService {

    /** 发送通知 */
    Long send(Notice notice);

    /** 当前用户通知分页 */
    PageResult<NoticeDTO> pageCurrentUser(int pageNum, int pageSize);

    /** 标记已读 */
    void markRead(Long id);

    /** 统计未读数 */
    int unreadCount();
}
