package com.company.gdaiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LoveAppTest {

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
        content = loveApp.chat(message, chatId);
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
}
