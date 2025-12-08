package com.company.gdaiagent.app;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.AdvisedRequest;
import org.springframework.ai.chat.client.advisor.api.AdvisedResponse;

/**
 * 自定义日志记录 Advisor
 * 通过拦截器模式实现请求和响应的日志记录
 */
@Slf4j
public class MyLoggerAdvisor implements CallAroundAdvisor {

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return 0;
    }

    /**
     * 记录请求信息
     */
    private AdvisedRequest before(AdvisedRequest request) {
//        log.info("AI Request: {}", request.userText());
        return request;
    }

    /**
     * 记录响应信息
     */
    private void observeAfter(AdvisedResponse advisedResponse) {
        if (advisedResponse != null && advisedResponse.response() != null 
                && advisedResponse.response().getResult() != null) {
            String responseText = advisedResponse.response().getResult().getOutput().getText();
//            log.info("AI Response: {}", responseText);
        }
    }

    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        // 记录请求
        advisedRequest = before(advisedRequest);
        
        // 执行实际的调用
        AdvisedResponse advisedResponse = chain.nextAroundCall(advisedRequest);
        
        // 记录响应
        observeAfter(advisedResponse);
        
        return advisedResponse;
    }
}

