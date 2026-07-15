package com.ekb.knowledge.controller;

import com.ekb.common.result.PageResult;
import com.ekb.common.result.Result;
import com.ekb.knowledge.dto.NoticeDTO;
import com.ekb.knowledge.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 通知 Controller
 */
@RestController
@RequestMapping("/api/kb/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @GetMapping
    public Result<PageResult<NoticeDTO>> page(@RequestParam(defaultValue = "1") int pageNum,
                                               @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(noticeService.pageCurrentUser(pageNum, pageSize));
    }

    @PutMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable Long id) {
        noticeService.markRead(id);
        return Result.success();
    }

    @GetMapping("/unread-count")
    public Result<Integer> unreadCount() {
        return Result.success(noticeService.unreadCount());
    }
}
