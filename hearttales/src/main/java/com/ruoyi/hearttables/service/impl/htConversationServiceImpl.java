package com.ruoyi.hearttables.service.impl;

import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.hearttables.domain.HtConversation;
import com.ruoyi.hearttables.mapper.htConversationMapper;
import com.ruoyi.hearttables.service.htConversationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class htConversationServiceImpl implements htConversationService {
    @Autowired
    private htConversationMapper conversationMapper;

    @Override
    public List<HtConversation> selectConversationList(HtConversation conversation) {
        conversation.setUserId(SecurityUtils.getUserId());
        return conversationMapper.selectConversationList(conversation);
    }

    @Override
    public int insertConversation(HtConversation conversation) {
        conversation.setUserId(SecurityUtils.getUserId());
        return conversationMapper.insertConversation(conversation);
    }

    @Override
    public HtConversation selectConversationById(Long conversationId) {

        return conversationMapper.selectConversationById(conversationId);
    }
}
