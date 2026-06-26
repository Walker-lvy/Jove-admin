package com.jove.message.controller;

import com.jove.common.core.R;
import com.jove.message.service.SysMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 通知收件端点（仅供右上角铃铛使用）
 * - GET  /message/inbox/unread/count
 * - GET  /message/inbox/list  (offlinePull=true 时拉离线积压)
 * - PUT  /message/inbox/{id}/read
 */
@RestController
@RequestMapping("/message/inbox")
@RequiredArgsConstructor
public class MessageInboxController {

    private final SysMessageService sysMessageService;

    @GetMapping("/unread/count")
    public R<Long> unreadCount() {
        return R.ok(sysMessageService.countUnread());
    }

    @GetMapping("/list")
    public R<Object> list(@RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "3") int pageSize,
                          @RequestParam(defaultValue = "true") boolean isOfflinePull) {
        return R.ok(sysMessageService.inboxList(null, pageNum, pageSize, isOfflinePull));
    }

    @PutMapping("/{id}/read")
    public R<Void> read(@PathVariable Long id) {
        sysMessageService.markRead(id);
        return R.ok();
    }
}
