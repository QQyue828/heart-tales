package com.ruoyi.hearttables.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class HtPersonaTemplate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 画像名称（中文展示） */
    private String templateName;

    /** 画像编码（英文唯一） */
    private String templateCode;

    /** 系统提示词 */
    private String systemPrompt;

    /** 提示词版本号 */
    private String promptVersion;

    /** 状态（0启用 1停用） */
    private String status;

    /** 备注 */
    private String remark;

    /** 创建者 */
    private String createBy;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新者 */
    private String updateBy;

    /** 更新时间 */
    private LocalDateTime updateTime;
}