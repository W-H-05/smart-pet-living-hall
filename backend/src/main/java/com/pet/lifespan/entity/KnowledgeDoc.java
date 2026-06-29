package com.pet.lifespan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识库文档实体
 */
@Data
@TableName("knowledge_doc")
public class KnowledgeDoc {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;
    private String category;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private String contentSummary;
    private String vectorStatus;
    private Integer chunkCount;
    private Integer vectorCount;
    private Long uploaderId;
    private LocalDateTime uploadTime;
    private LocalDateTime lastVectorTime;
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}