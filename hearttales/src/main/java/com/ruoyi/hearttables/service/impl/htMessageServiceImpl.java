package com.ruoyi.hearttables.service.impl;

import com.ruoyi.hearttables.domain.HtMessage;
import com.ruoyi.hearttables.mapper.htMessageMapper;
import com.ruoyi.hearttables.service.htMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class htMessageServiceImpl implements htMessageService {
    @Autowired
    private htMessageMapper messageMapper;
    @Override
    public List<HtMessage> selectMessageList(HtMessage message) {
        return messageMapper.selectMessageList(message);
    }

    @Override
    public int insertMessage(HtMessage userMsg) {
        return messageMapper.insertMessage(userMsg);
    }

    @Override
    public List<Map<String, Object>> selectdailyMinutes(String rangeType) {
        return messageMapper.selectdailyMinutes(rangeType);
    }

    @Override
    public List<Map<String, Object>> selectuserTop10(String rangeType) {
        return messageMapper.selectuserTop10(rangeType);
    }
}
