package com.ruoyi.hearttables.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.hearttables.domain.HtConversation;
import com.ruoyi.hearttables.domain.HtMessage;
import com.ruoyi.hearttables.domain.HtPersonaTemplate;
import com.ruoyi.hearttables.domain.RunningChat;
import com.ruoyi.hearttables.service.HearttalesAiService;
import com.ruoyi.hearttables.service.htConversationService;
import com.ruoyi.hearttables.service.htMessageService;
import com.ruoyi.hearttables.service.htPersonaTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@RestController
@RequestMapping("/hearttales/chat")
public class chatController extends BaseController {
    //多线程下的安全Map,用于管理会话和线程
    private final ConcurrentMap<String,RunningChat> runningChats =new ConcurrentHashMap<>();

    @Autowired
    private htMessageService messageService;

    @Autowired
    private htConversationService conversationService;

    @Autowired
    private htPersonaTemplateService personaTemplateService;

    @Autowired
    private HearttalesAiService aiService;
    /**
     * 对话接口
     */
    @PreAuthorize("@ss.hasPermi('hearttales:chat:send')")
    @PostMapping("/send")
    public AjaxResult send(@RequestBody Map<String,Object> body)
    {
        //获取数据，开启线程
        Long conversationId =Long.valueOf(String.valueOf(body.get("conversationId")));
        String content =String.valueOf(body.get("content"));
        Long userId = SecurityUtils.getUserId();
        //用于标识唯一会话
        String chatKey =userId +":"+conversationId;
        //创建会话线程
        RunningChat runningChat=new RunningChat(Thread.currentThread());
        runningChats.put(chatKey,runningChat);

        //获取用户会话数据，写入数据库
        HtMessage userMsg =new HtMessage();
        userMsg.setConversationId(conversationId);
        userMsg.setUserId(userId);
        userMsg.setRole("user");
        userMsg.setContent(content);
        messageService.insertMessage(userMsg);
        //设置保底提示词和版本
        String systemPrompt="你是校园心理倾诉陪伴助手。请始终使用温和、正向、尊重的表达。";
        String promptVersion ="V1";

        //查询对话
        HtConversation conversation =conversationService.selectConversationById(conversationId);
        if (conversation !=null && conversation.getPersonaTemplateId() !=null){
            //根据PersonaTemplateId查询画像模板
            HtPersonaTemplate person =personaTemplateService.selectPersonaTemplateById(conversation.getPersonaTemplateId());
            if(person !=null){
                if (person.getSystemPrompt() !=null && !person.getSystemPrompt().isBlank()){
                    systemPrompt =person.getSystemPrompt();
                }
                if (person.getPromptVersion() !=null && !person.getPromptVersion().isBlank()){
                    promptVersion=person.getPromptVersion();
                }
            }
        }

        //设置回复语句
        String reply;
        try{
            //调用大模型进行回复
//            Thread.sleep(1000);
            reply = aiService.chat(systemPrompt,content);
//            reply="你好！！！";
            //TODO 接入大模型
        } catch (Exception e) {
            //异常处理
            if(runningChat.isStopped()){
                reply="已手动终止";
            }else {
                reply="我收到了你的内容，建议先做一次深呼吸，然后把当前最困扰你的一件事拆分成三步，我们一起逐步解决。";
            }
        }finally {
            //线程安全处理
            runningChats.remove(chatKey,runningChat);
            if (runningChat.isStopped()){
                Thread.interrupted();
            }
        }

        HtMessage AIMsg =new HtMessage();
        AIMsg.setConversationId(conversationId);
        AIMsg.setUserId(userId);
        AIMsg.setRole("assistant");
        AIMsg.setRiskLevel("Low");
        AIMsg.setPromptVersion(promptVersion);
        AIMsg.setContent(reply);
        messageService.insertMessage(AIMsg);

        Map<String,Object> data =new HashMap<>();
        data.put("conversationId",conversationId);
        data.put("reply",reply);
        data.put("stopped",runningChat.isStopped());
        data.put("promptVersion",promptVersion);


        return success(data);
    }
    /**
     * 对话接口
     */
    @PreAuthorize("@ss.hasPermi('hearttales:chat:stop')")
    @PostMapping("/stop")
    public AjaxResult stop(@RequestBody Map<String,Object> body)
    {
        //获取数据，开启线程
        Long conversationId =Long.valueOf(String.valueOf(body.get("conversationId")));
        Long userId = SecurityUtils.getUserId();
        //用于标识唯一会话
        String chatKey =userId +":"+conversationId;
        RunningChat runningChat =runningChats.get(chatKey);
        boolean stopped =false;
        if(runningChat !=null){
            runningChat.stop();
            stopped =true;
        }
        Map<String,Object> data =new HashMap<>();
        data.put("conversationId",conversationId);
        data.put("stopped",stopped);
        return success(data);
    }
}
