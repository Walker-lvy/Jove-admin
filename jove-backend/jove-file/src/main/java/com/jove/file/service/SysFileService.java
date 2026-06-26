package com.jove.file.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jove.common.core.PageResult;
import com.jove.common.exception.ServiceException;
import com.jove.file.domain.SysFile;
import com.jove.file.mapper.SysFileMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 文件存储服务
 *
 * @author jove
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysFileService {

    private final SysFileMapper sysFileMapper;
    private final FileStorageStrategy storageStrategy;

    /**
     * 上传文件
     *
     * @param file      上传的文件
     * @param bizModule 业务模块标识（可选）
     * @param bizId     业务实体ID（可选）
     * @return 文件记录
     */
    public SysFile upload(MultipartFile file, String bizModule, String bizId) {
        String originalName = file.getOriginalFilename();
        String suffix = FileUtil.extName(originalName);
        String storedName = IdUtil.fastSimpleUUID() + (suffix != null ? "." + suffix : "");
        String subDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));

        String filePath = storageStrategy.upload(file, storedName, subDir);

        SysFile sysFile = new SysFile();
        sysFile.setOriginalName(originalName);
        sysFile.setStoredName(storedName);
        sysFile.setFilePath(filePath);
        sysFile.setFileSize(file.getSize());
        sysFile.setFileType(file.getContentType());
        sysFile.setFileSuffix(suffix);
        sysFile.setStorageType("local");
        sysFile.setBizModule(bizModule);
        sysFile.setBizId(bizId);
        sysFile.setUrl("/file/download/" + sysFile.getId());

        sysFileMapper.insert(sysFile);

        sysFile.setUrl("/file/download/" + sysFile.getId());
        sysFileMapper.updateById(sysFile);

        return sysFile;
    }

    /**
     * 下载文件
     *
     * @param id 文件ID
     * @return 文件输入流和文件信息
     */
    public FileDownloadResult download(Long id) {
        SysFile sysFile = sysFileMapper.selectById(id);
        if (sysFile == null) {
            throw new ServiceException("文件不存在");
        }

        InputStream inputStream = storageStrategy.download(sysFile.getFilePath());
        return new FileDownloadResult(inputStream, sysFile.getOriginalName(), sysFile.getFileType());
    }

    /**
     * 删除文件
     *
     * @param ids 文件ID列表
     */
    public void delete(List<Long> ids) {
        for (Long id : ids) {
            SysFile sysFile = sysFileMapper.selectById(id);
            if (sysFile != null) {
                storageStrategy.delete(sysFile.getFilePath());
                sysFileMapper.deleteById(id);
            }
        }
    }

    /**
     * 分页查询文件列表
     */
    public PageResult<SysFile> page(String originalName, int pageNum, int pageSize) {
        LambdaQueryWrapper<SysFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(originalName != null && !originalName.isEmpty(), SysFile::getOriginalName, originalName);
        wrapper.orderByDesc(SysFile::getCreateTime);

        Page<SysFile> page = sysFileMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal());
    }

    /**
     * 文件下载结果封装
     */
    public record FileDownloadResult(InputStream inputStream, String fileName, String contentType) {
    }

    /**
     * 根据业务模块和业务ID查询文件列表
     *
     * @param bizModule 业务模块标识
     * @param bizId     业务实体ID
     * @return 文件列表
     */
    public List<SysFile> getByBiz(String bizModule, String bizId) {
        LambdaQueryWrapper<SysFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysFile::getBizModule, bizModule);
        wrapper.eq(SysFile::getBizId, bizId);
        wrapper.orderByAsc(SysFile::getCreateTime);
        return sysFileMapper.selectList(wrapper);
    }

    /**
     * 根据业务模块和业务ID删除所有关联文件
     *
     * @param bizModule 业务模块标识
     * @param bizId     业务实体ID
     */
    public void deleteByBiz(String bizModule, String bizId) {
        LambdaQueryWrapper<SysFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysFile::getBizModule, bizModule);
        wrapper.eq(SysFile::getBizId, bizId);
        List<SysFile> files = sysFileMapper.selectList(wrapper);
        for (SysFile f : files) {
            storageStrategy.delete(f.getFilePath());
            sysFileMapper.deleteById(f.getId());
        }
    }
}
