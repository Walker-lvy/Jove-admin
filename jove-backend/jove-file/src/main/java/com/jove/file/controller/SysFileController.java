package com.jove.file.controller;

import com.jove.common.core.PageResult;
import com.jove.common.core.R;
import com.jove.file.domain.SysFile;
import com.jove.file.service.SysFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 文件存储控制器
 *
 * @author jove
 */
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class SysFileController {

    private final SysFileService sysFileService;

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    @PreAuthorize("hasAuthority('file:upload')")
    public R<SysFile> upload(@RequestParam("file") MultipartFile file,
                             @RequestParam(required = false) String bizModule,
                             @RequestParam(required = false) String bizId) {
        return R.ok(sysFileService.upload(file, bizModule, bizId));
    }

    /**
     * 下载文件
     */
    @GetMapping("/download/{id}")
    @PreAuthorize("hasAuthority('file:download')")
    public ResponseEntity<InputStreamResource> download(@PathVariable Long id) {
        SysFileService.FileDownloadResult result = sysFileService.download(id);

        String encodedName = URLEncoder.encode(result.fileName(), StandardCharsets.UTF_8)
                .replace("+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
                .contentType(result.contentType() != null
                        ? MediaType.parseMediaType(result.contentType())
                        : MediaType.APPLICATION_OCTET_STREAM)
                .body(new InputStreamResource(result.inputStream()));
    }

    /**
     * 分页查询文件列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('file:list')")
    public R<PageResult<SysFile>> list(@RequestParam(required = false) String originalName,
                                       @RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(sysFileService.page(originalName, pageNum, pageSize));
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/{ids}")
    @PreAuthorize("hasAuthority('file:remove')")
    public R<Void> delete(@PathVariable List<Long> ids) {
        sysFileService.delete(ids);
        return R.ok();
    }

    /**
     * 根据业务模块和业务ID查询文件列表
     */
    @GetMapping("/biz")
    public R<List<SysFile>> getByBiz(@RequestParam String bizModule,
                                     @RequestParam String bizId) {
        return R.ok(sysFileService.getByBiz(bizModule, bizId));
    }

    /**
     * 根据业务模块和业务ID删除所有关联文件
     */
    @DeleteMapping("/biz")
    public R<Void> deleteByBiz(@RequestParam String bizModule,
                               @RequestParam String bizId) {
        sysFileService.deleteByBiz(bizModule, bizId);
        return R.ok();
    }
}
