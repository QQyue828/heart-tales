package com.ruoyi.hearttables.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.hearttables.domain.HtPersonaTemplate;
import com.ruoyi.hearttables.service.htPersonaTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hearttales/persona")
public class personaTemplateController extends BaseController {

    @Autowired
    private htPersonaTemplateService tempService;

    /**
     * 获取画像列表
     */
    @PreAuthorize("@ss.hasPermi('hearttales:persona:list')")
    @GetMapping("/list")
    public TableDataInfo list(HtPersonaTemplate ht)
    {
        startPage();
        List<HtPersonaTemplate> hts = tempService.selectPersonaTemplateList(ht);
        return getDataTable(hts);
    }
    /**
     * 新增画像
     */
    @PreAuthorize("@ss.hasPermi('hearttales:persona:add')")
    @PostMapping
    public AjaxResult add(@RequestBody HtPersonaTemplate ht)
    {
        return toAjax(tempService.insertPersonaTemplateList(ht));
    }
    /**
     * 查询指定id模板
     */
    @PreAuthorize("@ss.hasPermi('hearttales:persona:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        HtPersonaTemplate ht = tempService.selectPersonaTemplateById(id);
        return success(ht);
    }
    /**
     * 修改画像信息
     */
    @PreAuthorize("@ss.hasPermi('hearttales:persona:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody HtPersonaTemplate ht)
    {
        ht.setUpdateBy(getLoginUser().getUser().getNickName());
        return toAjax(tempService.updatePersonaTemplate(ht));
    }
    /**
     * 删除画像
     */
    @PreAuthorize("@ss.hasPermi('hearttales:persona:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(tempService.removePersonaTemplate(ids));
    }


}
