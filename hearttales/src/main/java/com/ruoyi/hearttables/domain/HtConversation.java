package com.ruoyi.hearttables.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class HtConversation implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 用户ID（sys_user.user_id） */
    private Long userId;

    /** 会话标题 */
    private String title;

    /** 画像模板ID（ht_persona_template.id） */
    private Long personaTemplateId;

    /** 状态（0正常 1关闭） */
    private String status;

    /** 首条消息时间 */
    private LocalDateTime firstMessageTime;

    /** 末条消息时间 */
    private LocalDateTime lastMessageTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}