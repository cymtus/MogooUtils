package com.mogoo.mogooutils.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_import_log")
public class ImportLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String fileName;
    private String fileMd5;
    private Integer totalRows;
    private Integer inserted;
    private Integer updated;
    private String status;
    private String errorDetail;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime importTime;
}