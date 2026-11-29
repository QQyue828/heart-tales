package com.ruoyi.hearttables.service;

import com.ruoyi.hearttables.domain.HtPersonaTemplate;

import java.util.List;

public interface htPersonaTemplateService {
    List<HtPersonaTemplate> selectPersonaTemplateList(HtPersonaTemplate ht);

    int insertPersonaTemplateList(HtPersonaTemplate ht);

    int updatePersonaTemplate(HtPersonaTemplate ht);

    HtPersonaTemplate selectPersonaTemplateById(Long id);

    int removePersonaTemplate(Long[] ids);
}
