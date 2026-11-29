package com.ruoyi.hearttables.service.impl;

import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.hearttables.domain.HtPersonaTemplate;
import com.ruoyi.hearttables.mapper.htPersonaTemplateMapper;
import com.ruoyi.hearttables.service.htPersonaTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class htPersonaTemplateServiceImpl implements htPersonaTemplateService {

    @Autowired
    private htPersonaTemplateMapper htPersonaTemplateMapper;


    @Override
    public List<HtPersonaTemplate> selectPersonaTemplateList(HtPersonaTemplate ht) {
        return htPersonaTemplateMapper.selectPersonaTemplateList(ht);
    }

    @Override
    public int insertPersonaTemplateList(HtPersonaTemplate ht) {
        ht.setCreateBy(SecurityUtils.getLoginUser().getUsername());
        return htPersonaTemplateMapper.insertPersonaTemplateList(ht);
    }

    @Override
    public int updatePersonaTemplate(HtPersonaTemplate ht) {
        return htPersonaTemplateMapper.updatePersonaTemplate(ht);
    }

    @Override
    public HtPersonaTemplate selectPersonaTemplateById(Long id) {
        return htPersonaTemplateMapper.selectPersonaTemplateById(id);
    }

    @Override
    public int removePersonaTemplate(Long[] ids) {
        return htPersonaTemplateMapper.removePersonaTemplate(ids);
    }


}
