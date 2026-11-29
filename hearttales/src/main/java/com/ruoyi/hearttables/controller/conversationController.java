package com.ruoyi.hearttables.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.hearttables.domain.HtConversation;

import com.ruoyi.hearttables.service.htConversationService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hearttales/conversation")
public class conversationController extends BaseController {
    @Autowired
    private htConversationService conversationService;
    /**
     * 获取会话列表
     */
    @PreAuthorize("@ss.hasPermi('hearttales:conversation:list')")
    @GetMapping("/list")
    public TableDataInfo list(HtConversation conversation)
    {
        startPage();
        List<HtConversation> htcs = conversationService.selectConversationList(conversation);
        return getDataTable(htcs);
    }
    /**
     * 创建新会话
     */
    @PreAuthorize("@ss.hasPermi('hearttales:conversation:add')")
    @PostMapping("/create")
    public AjaxResult add(@RequestBody HtConversation conversation)
    {
        return toAjax(conversationService.insertConversation(conversation));
    }

}
