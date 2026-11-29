package com.ruoyi.hearttables.service.impl;


import com.ruoyi.hearttables.config.HearttablesAIProperties;
import com.ruoyi.hearttables.service.HearttalesAiService;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionRequest;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionResult;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessageRole;
import com.volcengine.ark.runtime.service.ArkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class HearttalesAiServiceImpl implements HearttalesAiService {

    @Autowired
    private ArkService arkService;
    @Autowired
    private HearttablesAIProperties properties;

    @Override
    public String chat(String systemPrompt, String content) {
        final List<ChatMessage> messages = new ArrayList<>();
        final ChatMessage systemMessage =ChatMessage.builder().role(ChatMessageRole.SYSTEM).content(systemPrompt).build();
        final ChatMessage userMessage = ChatMessage.builder().role(ChatMessageRole.USER).content(content).build();
        messages.add(systemMessage);
        messages.add(userMessage);

        ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                // 指定您创建的方舟推理接入点 ID，此处已帮您修改为您的推理接入点 ID
                .model(properties.resolveModel())
                .messages(messages)
                .temperature(properties.getTemperature())
                .maxTokens(properties.getMaxTokens())
                .build();
        ChatCompletionResult chatCompletion =arkService.createChatCompletion(chatCompletionRequest);
        if (chatCompletion ==null || chatCompletion.getChoices() == null || chatCompletion.getChoices().isEmpty()){
            return "我收到了你的内容。建议先做一次深呼吸，然后把当前最困扰你的一件事拆分成三步，我们一起逐步解决。";
        }
        ChatMessage message =chatCompletion.getChoices().get(0).getMessage();
        if(message == null || message.getContent() == null){
            return "我收到了你的内容。建议先做一次深呼吸，然后把当前最困扰你的一件事拆分成三步，我们一起逐步解决。";
        }
        return String.valueOf(message.getContent());
    }
}
