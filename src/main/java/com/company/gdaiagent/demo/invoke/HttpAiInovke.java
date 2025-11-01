package com.company.gdaiagent.demo.invoke;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;

public class HttpAiInovke {
    public static void main(String[] args) {
        // 1. 配置API地址和密钥
        String apiUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";
        String apiKey = TestApiKey.API_KEY; // 从环境变量获取API Key

        if (apiKey == null || apiKey.isEmpty()) {
            System.err.println("请配置环境变量 DASHSCOPE_API_KEY");
            return;
        }

        // 2. 构建请求体
        JSONObject requestBody = new JSONObject();
        requestBody.set("model", "qwen-plus");

        // 构建messages数组
        JSONArray messages = new JSONArray();
        // system消息
        JSONObject systemMsg = new JSONObject();
        systemMsg.set("role", "system");
        systemMsg.set("content", "You are a helpful assistant.");
        messages.add(systemMsg);
        // user消息
        JSONObject userMsg = new JSONObject();
        userMsg.set("role", "user");
        userMsg.set("content", "你是谁？");
        messages.add(userMsg);

        requestBody.set("messages", messages);

        // 3. 发送POST请求
        try {
            HttpResponse response = HttpRequest.post(apiUrl)
                    .header("Authorization", "Bearer " + apiKey) // 认证头
                    .header("Content-Type", "application/json")  // 内容类型
                    .body(requestBody.toString())                // 请求体
                    .execute();                                   // 执行请求

            // 4. 处理响应
            System.out.println("响应状态码：" + response.getStatus());
            System.out.println("响应内容：" + response.body());
        } catch (Exception e) {
            System.err.println("请求失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
}
