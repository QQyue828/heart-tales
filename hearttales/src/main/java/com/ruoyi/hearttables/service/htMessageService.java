package com.ruoyi.hearttables.service;

import com.ruoyi.hearttables.domain.HtMessage;

import java.util.List;
import java.util.Map;

public interface htMessageService {
    List<HtMessage> selectMessageList(HtMessage message);

    int insertMessage(HtMessage userMsg);

    List<Map<String, Object>> selectdailyMinutes(String rangeType);

    List<Map<String, Object>> selectuserTop10(String rangeType);
}
