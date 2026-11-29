package com.ruoyi.hearttables.mapper;

import com.ruoyi.hearttables.domain.HtConversation;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface htConversationMapper {
    List<HtConversation> selectConversationList(HtConversation ht);

    int insertConversation(HtConversation conversation);

    HtConversation selectConversationById(Long conversationId);
}