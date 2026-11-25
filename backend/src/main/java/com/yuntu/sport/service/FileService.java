package com.yuntu.sport.service;

import com.yuntu.sport.common.BizException;
import com.yuntu.sport.common.LoginUser;
import com.yuntu.sport.entity.SysFile;
import com.yuntu.sport.mapper.SysFileMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 通用文件上传：落盘到项目根 uploads/&lt;bizType&gt;/，同时写 sys_file 记录。
 *
 * 需求 6「上传校验扩展名与 MIME」：只允许图片与 PDF，且同时校验扩展名与 Content-Type，
 * 两者任一不符直接拒绝，避免改后缀上传脚本。
 */
@Slf4j
@Service
public class FileService {

    private static final List<String> ALLOW_EXT = List.of("jpg", "jpeg", "png", "webp", "gif", "pdf");
    private static final List<String> ALLOW_MIME = List.of(
            "image/jpeg", "image/png", "image/webp", "image/gif", "application/pdf");

    @Value("${app.upload-path}")
    private String uploadPath;

    @Resource
    private SysFileMapper fileMapper;

    public Map<String, Object> upload(MultipartFile file, String bizType) {
        if (file == null || file.isEmpty()) {
            throw new BizException(400, "请选择要上传的文件");
        }
        String origin = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String ext = origin.contains(".") ? origin.substring(origin.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        if (!ALLOW_EXT.contains(ext)) {
            throw new BizException(400, "只允许上传 " + String.join(" / ", ALLOW_EXT) + " 格式");
        }
        String mime = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOW_MIME.contains(mime)) {
            throw new BizException(400, "文件类型不被允许：" + mime);
        }
        if (file.getSize() > 20L * 1024 * 1024) {
            throw new BizException(400, "文件不能超过 20MB");
        }
        String type = bizType == null || bizType.isBlank() ? "common" : bizType.replaceAll("[^a-zA-Z]", "");
        File dir = new File(uploadPath, type);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BizException(500, "上传目录创建失败");
        }
        String name = UUID.randomUUID().toString().replace("-", "").substring(0, 16) + "." + ext;
        File dest = new File(dir, name);
        try {
            file.transferTo(dest.getAbsoluteFile());
        } catch (Exception e) {
            log.error("文件保存失败", e);
            throw new BizException(500, "文件保存失败");
        }

        SysFile record = new SysFile();
        record.setBizType(type);
        record.setOriginName(origin);
        record.setStoragePath("/uploads/" + type + "/" + name);
        record.setFileSize(file.getSize());
        record.setMimeType(mime);
        record.setUploaderId(LoginUser.id());
        record.setCreateTime(LocalDateTime.now());
        fileMapper.insert(record);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("fileId", record.getId());
        data.put("url", record.getStoragePath());
        data.put("name", origin);
        return data;
    }
}
