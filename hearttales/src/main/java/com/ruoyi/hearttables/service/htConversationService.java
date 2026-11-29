package com.ruoyi.hearttables.service;

import com.ruoyi.hearttables.domain.HtConversation;


import java.util.List;


public interface htConversationService {
    List<HtConversation> selectConversationList(HtConversation conversation);

    int insertConversation(HtConversation conversation);

    HtConversation selectConversationById(Long conversationId);
}
