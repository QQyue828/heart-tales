package com.ruoyi.hearttables.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class HtMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 会话ID */
    private Long conversationId;

    /** 用户ID */
    private Long userId;

    /** 角色（user/assistant） */
    private String role;

    /** 消息内容 */
    private String content;

    /** 语音地址（可空） */
    private String voiceUrl;

    /** 提示词版本号 */
    private String promptVersion;

    /** 风险等级 */
    private String riskLevel;

    /** 创建时间 */
    private LocalDateTime createTime;
}