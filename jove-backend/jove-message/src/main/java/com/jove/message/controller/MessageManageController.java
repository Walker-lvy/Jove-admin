package com.jove.message.controller;

import com.jove.common.core.PageResult;
import com.jove.common.core.R;
import com.jove.message.domain.dto.MessageDetailVo;
import com.jove.message.domain.dto.ReceiverDetailVo;
import com.jove.message.domain.dto.SendMessageForm;
import com.jove.message.domain.dto.query.MessageQuery;
import com.jove.message.service.SysMessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/message/manage")
@RequiredArgsConstructor
public class MessageManageController {

    private final SysMessageService sysMessageService;

    @PostMapping("/send")
    @PreAuthorize("hasAuthority('message:send')")
    public R<Long> send(@Valid @RequestBody SendMessageForm form) {
        return R.ok(sysMessageService.send(form));
    }

    @PostMapping("/draft")
    @PreAuthorize("hasAuthority('message:send')")
    public R<Long> saveDraft(@RequestBody SendMessageForm form) {
        return R.ok(sysMessageService.saveDraft(form));
    }

    @PutMapping("/{id}/draft")
    @PreAuthorize("hasAuthority('message:send')")
    public R<Void> updateDraft(@PathVariable Long id, @RequestBody SendMessageForm form) {
        sysMessageService.updateDraft(id, form);
        return R.ok();
    }

    @PutMapping("/{id}/send")
    @PreAuthorize("hasAuthority('message:send')")
    public R<Void> sendDraft(@PathVariable Long id) {
        sysMessageService.sendDraft(id);
        return R.ok();
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('message:send')")
    public R<PageResult<MessageDetailVo>> list(MessageQuery query,
                                                @RequestParam(defaultValue = "1") int pageNum,
                                                @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(sysMessageService.manageList(query, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('message:send')")
    public R<MessageDetailVo> detail(@PathVariable Long id) {
        return R.ok(sysMessageService.manageDetail(id));
    }

    @GetMapping("/{id}/receivers")
    @PreAuthorize("hasAuthority('message:send')")
    public R<PageResult<ReceiverDetailVo>> receivers(@PathVariable Long id,
                                                    @RequestParam(defaultValue = "1") int pageNum,
                                                    @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(sysMessageService.manageReceivers(id, pageNum, pageSize));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('message:send')")
    public R<Void> cancel(@PathVariable Long id) {
        sysMessageService.cancel(id);
        return R.ok();
    }

    @PutMapping("/{id}/revoke")
    @PreAuthorize("hasAuthority('message:send')")
    public R<Void> revoke(@PathVariable Long id) {
        sysMessageService.revoke(id);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('message:send')")
    public R<Void> delete(@PathVariable Long id) {
        sysMessageService.delete(id);
        return R.ok();
    }
}
