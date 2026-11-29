package com.ruoyi.hearttables.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.hearttables.domain.HtPersonaTemplate;
import com.ruoyi.hearttables.service.htMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/hearttales/admin")
public class adminController extends BaseController {
    @Autowired
    private htMessageService messageService;
    /**
     * 使用列表
     */
    @PreAuthorize("@ss.hasPermi('hearttales:usage:query')")
    @GetMapping("/usage/daily-minutes")
    public AjaxResult dailyMinutes(@RequestParam String rangeType)
    {
        List<Map<String,Object>> list = messageService.selectdailyMinutes(rangeType);
        return success(list);
    }
    /**
     * top 10
     */
    @PreAuthorize("@ss.hasPermi('hearttales:usage:query')")
    @GetMapping("/usage/user-top10")
    public AjaxResult userTop10(@RequestParam String rangeType)
    {
        List<Map<String,Object>> list = messageService.selectuserTop10(rangeType);
        return success(list);
    }
}
