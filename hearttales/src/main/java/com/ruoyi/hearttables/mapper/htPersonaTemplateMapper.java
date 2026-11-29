package com.ruoyi.hearttables.mapper;

import com.ruoyi.hearttables.domain.HtPersonaTemplate;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface htPersonaTemplateMapper {
    List<HtPersonaTemplate> selectPersonaTemplateList(HtPersonaTemplate ht);

    int insertPersonaTemplateList(HtPersonaTemplate ht);

    int updatePersonaTemplate(HtPersonaTemplate ht);

    HtPersonaTemplate selectPersonaTemplateById(Long id);


    int removePersonaTemplate(Long[] ids);
}
