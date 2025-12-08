package com.company.gdaiagent.app;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.api.AdvisedRequest;
import org.springframework.ai.chat.client.advisor.api.AdvisedResponse;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisorChain;

@Slf4j
public class EmotionAnalysisAdvisor implements CallAroundAdvisor {

    /**
     * 请求前处理：分析用户情感
     */
    private AdvisedRequest before(AdvisedRequest request) {
        String userText = request.userText();
        String emotion = analyzEmotion(userText);
        log.info("用户情绪分析: {} | 用户消息: {}", emotion, userText);

        // 如果需要修改请求，在这里构建新的请求
        // 当前只记录日志，不修改请求
        return request;
    }

    /**
     * 响应后处理：可以在这里处理响应
     */
    private void observeAfter(AdvisedResponse response) {
        // 如果需要，可以在这里记录响应相关的信息
    }

    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        // 请求前处理
        advisedRequest = before(advisedRequest);

        // 执行调用
        AdvisedResponse response = chain.nextAroundCall(advisedRequest);

        // 响应后处理
        observeAfter(response);

        return response;
    }

    @Override
    public String getName() {
        return "EmotionAnalysisAdvisor";
    }

    @Override
    public int getOrder() {
        return 1;
    }


    private String analyzEmotion(String text) {
        if (text == null || text.isEmpty()) {
            return "未知";
        }
        if (text.contains("开心") || text.contains("高兴") || text.contains("快乐")) {
            return "积极";
        }
        if (text.contains("难过") || text.contains("伤心") || text.contains("痛苦")) {
            return "消极";
        }
        return "中性";
    }
}
