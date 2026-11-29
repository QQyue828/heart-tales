package com.ruoyi.hearttables.mapper;

import com.ruoyi.hearttables.domain.HtMessage;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface htMessageMapper {
    List<HtMessage> selectMessageList(HtMessage ht);


    int insertMessage(HtMessage userMsg);

    List<Map<String, Object>> selectdailyMinutes(String rangeType);

    List<Map<String, Object>> selectuserTop10(String rangeType);
}