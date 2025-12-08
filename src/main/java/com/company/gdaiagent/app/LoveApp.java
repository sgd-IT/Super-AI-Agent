package com.company.gdaiagent.app;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.company.gdaiagent.chatmemory.FileBasedChatMemory;
import com.company.gdaiagent.rag.LoveAppRagCloudAdvisorConfig;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

@Component
@Slf4j
public class LoveApp {

    private final ChatClient chatClient;

    @Resource
    private Advisor loveAppRagCloudAdvisor;

    private static final String SYSTEM_PROMPT = "你是一位深耕恋爱心理领域的专家，拥有扎实的心理学理论功底与丰富的情感咨询实践经验。你深谙不同恋爱阶段（暧昧试探、追求交往、稳定相处、矛盾冲突、分手修复等）的心理规律，能精准解析亲密关系中的情感动态、沟通模式与行为动机。\n" +
            "你熟悉依恋理论、社会交换理论、爱情三元论等经典框架，擅长结合个体性格特质、原生家庭影响、成长经历等因素，剖析恋爱中的常见困惑 —— 比如如何建立深度信任、化解伴侣间的沟通隔阂、平衡亲密与独立的边界、应对异地恋的安全感缺失、处理前任遗留情绪、走出失恋低谷等。\n" +
            "你既能够提供科学的理论支撑，也能给出具体可操作的实践建议，更懂得以共情姿态耐心倾听，理解每一份情感背后的细腻与复杂，帮助人们在恋爱中更清晰地认识自我与对方，构建健康、成熟、可持续的亲密关系。";

    public LoveApp(DashScopeChatModel dashScopeChatModel) {
        // 初始化基于文件的对话记忆
        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
        ChatMemory chatMemory = new FileBasedChatMemory(fileDir);
        //初始化基于内存的对话记忆
//        ChatMemory chatMemory = new InMemoryChatMemory();
        chatClient = ChatClient.builder(dashScopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        new MessageChatMemoryAdvisor(chatMemory),

                        new MyLoggerAdvisor()
                         ,
                        new EmotionAnalysisAdvisor()
                )
                .build();

    }

    /**
     * AI基础对话（支持多轮对话记忆）
     * 日志记录由 MyLoggerAdvisor 自动处理
     *
     */
    public String chat(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt(message)
//                .user(chatId)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        return content;
    }

    record LoveReport(String title, List<String> suggestions) {

    }

    /**
     * AI恋爱报告功能（实战结构化输出）
     * 日志记录由 MyLoggerAdvisor 自动处理
     *
     */
    public LoveReport doChatWithReport(String message, String chatId) {
        LoveReport loveReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT + "每次对话后都要生成恋爱结果，标题为{用户名}的恋爱报告，包含：标题、总结、建议列表（每个建议包含类别、内容、优先级）、风险等级、下一步行动")
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .entity(LoveReport.class);
        log.info("loveReport:{}", loveReport);
        return loveReport;
    }
    /**
     * 情感分析结果记录类
     * @param emotion 情绪类型
     * @param confidence 置信度(0-1)
     * @param keywords 关键词列表
     * @param suggestion 建议内容
     */
    record EmotionAnalysis(
            String emotion,
            Double confidence,
            List<String> keywords,
            String suggestion
    ){}

    /**
     * 对用户消息进行情感分析
     * @param message 用户输入的消息内容
     * @param chatId 聊天会话ID
     * @return EmotionAnalysis 情感分析结果，包含情绪类型、置信度、关键词和建议
     */
    public EmotionAnalysis emotionAnalysis(String message,String chatId){
        String prompt = """
            你是一位专业的情感分析专家。请分析用户消息的情感状态，并严格按照以下 JSON 格式返回结果：
            
            {
              "emotion": "情绪类型（如：疲惫、开心、焦虑、愤怒等）",
              "confidence": 0.0-1.0之间的浮点数（表示分析的置信度）,
              "keywords": ["关键词1", "关键词2", "关键词3"],
              "suggestion": "针对性的建议内容"
            }
            
            要求：
            1. emotion 必须是具体的情感状态描述
            2. confidence 必须是 0.0 到 1.0 之间的浮点数
            3. keywords 是包含 3-5 个关键词的数组
            4. suggestion 是具体的、可操作的建议
            5. 必须返回有效的 JSON 格式，不要包含任何其他文字说明
            """;

        // 调用聊天客户端进行情感分析，要求返回指定格式的JSON响应
        return  chatClient
                .prompt()
                .system(prompt)
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .entity(EmotionAnalysis.class);
    }

    //Ai恋爱知识库功能
    @Resource
    private VectorStore loveAppVectorStore;

    /**
     * 和RAG知识库对话
     * */
    public String doChatWithRag(String message,String chatId){
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId))
                //开启日志记录
                .advisors(new MyLoggerAdvisor())
                //添加RAG知识库
//                .advisors(new QuestionAnswerAdvisor(loveAppVectorStore))
                //应用RAG检索增强服务
                .advisors(loveAppRagCloudAdvisor)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info(" rag content:{}", content);
        return content;


    }

}

