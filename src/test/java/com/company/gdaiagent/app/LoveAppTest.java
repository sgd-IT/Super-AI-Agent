package com.company.gdaiagent.app;

import com.company.gdaiagent.demo.invoke.TestApiKey;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LoveAppTest {

    /**
     * 动态设置测试属性，直接引用 TestApiKey 中的 API key
     */
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.ai.dashscope.api-key", () -> TestApiKey.API_KEY);
        registry.add("spring.ai.dashscope.chat.api-key", () -> TestApiKey.API_KEY);
    }

    private static final Logger log = LoggerFactory.getLogger(LoveAppTest.class);

    @Resource
    private LoveApp loveApp;



    @Test
    void chat() {
        String chatId = UUID.randomUUID().toString();
        log.info("开始情感咨询对话，会话ID: {}", chatId);

        String message = "你好,我是木东";
        String content = loveApp.chat(message, chatId);
        log.info("用户消息: {}", message);
        log.info("AI回复: {}", content);

        message = "你是谁";
        content = String.valueOf(loveApp.emotionAnalysis(message, chatId));
        log.info("用户消息: {}", message);
        log.info("AI回复: {}", content);
        Assertions.assertNotNull(content);

        message = "我现在与我的女朋友分开了";
        content = loveApp.chat(message, chatId);
        log.info("用户消息: {}", message);
        log.info("AI回复: {}", content);
        Assertions.assertNotNull(content);

        message = "现在我该怎么办";
        content = loveApp.chat(message, chatId);
        log.info("用户消息: {}", message);
        log.info("AI回复: {}", content);
        Assertions.assertNotNull(content);

        log.info("情感咨询对话结束");
    }

    @Test
    void doChatWithReport() {
        String chatId = UUID.randomUUID().toString();
        log.info("开始情感咨询对话，会话ID: {}", chatId);

        String message = "我们组长喜欢上了一个女生，教教他怎么做";
        LoveApp.LoveReport loveReport = loveApp.doChatWithReport(message, chatId);
        Assertions.assertNotNull(loveReport);

    }

    @Test
    void doChatWithRag() {
        String chatId = UUID.randomUUID().toString();
        log.info("开始情感咨询对话，会话ID: {}", chatId);


        String message = "我喜欢温柔体贴会照顾人的，有推荐吗";
        String withRag = loveApp.doChatWithRag(message, chatId);
        Assertions.assertNotNull(withRag);

    }
}
