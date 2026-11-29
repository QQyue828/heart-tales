package com.ruoyi.hearttables.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.hearttables.domain.HtConversation;
import com.ruoyi.hearttables.domain.HtMessage;
import com.ruoyi.hearttables.service.htMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/hearttales/message")
public class messageController extends BaseController {
    @Autowired
    private htMessageService messageService;
    /**
     * 获取会话详细内容
     */
    @PreAuthorize("@ss.hasPermi('hearttales:message:list')")
    @GetMapping("/list")
    public TableDataInfo list(HtMessage message)
    {
        startPage();
        List<HtMessage> messages = messageService.selectMessageList(message);
        return getDataTable(messages);
    }
}
