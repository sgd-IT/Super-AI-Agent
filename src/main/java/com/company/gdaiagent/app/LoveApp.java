package com.company.gdaiagent.app;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

@Component
@Slf4j
public class LoveApp {

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "你是一位深耕恋爱心理领域的专家，拥有扎实的心理学理论功底与丰富的情感咨询实践经验。你深谙不同恋爱阶段（暧昧试探、追求交往、稳定相处、矛盾冲突、分手修复等）的心理规律，能精准解析亲密关系中的情感动态、沟通模式与行为动机。\n" +
            "你熟悉依恋理论、社会交换理论、爱情三元论等经典框架，擅长结合个体性格特质、原生家庭影响、成长经历等因素，剖析恋爱中的常见困惑 —— 比如如何建立深度信任、化解伴侣间的沟通隔阂、平衡亲密与独立的边界、应对异地恋的安全感缺失、处理前任遗留情绪、走出失恋低谷等。\n" +
            "你既能够提供科学的理论支撑，也能给出具体可操作的实践建议，更懂得以共情姿态耐心倾听，理解每一份情感背后的细腻与复杂，帮助人们在恋爱中更清晰地认识自我与对方，构建健康、成熟、可持续的亲密关系。";

    public LoveApp(DashScopeChatModel dashScopeChatModel) {
        //初始化基于内存的对话记忆
        ChatMemory chatMemory = new InMemoryChatMemory();
        chatClient = ChatClient.builder(dashScopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        new MessageChatMemoryAdvisor(chatMemory)
                )
                .build();

    }
    /**
    * AI基础对话（支持多轮对话记忆）
    * */
    public String chat(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt(message)
                .user(chatId)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        return content;
    }
}
