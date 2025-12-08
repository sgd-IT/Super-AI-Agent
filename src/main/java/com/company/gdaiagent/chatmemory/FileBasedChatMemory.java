package com.company.gdaiagent.chatmemory;


import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import org.objenesis.strategy.StdInstantiatorStrategy;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.PromptTemplate;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 基于文件持久化的对话记忆实现类。
 * 使用 Kryo 序列化技术将会话消息持久化到本地文件中，支持添加、获取和清空指定会话的消息记录。
 */
public class FileBasedChatMemory implements ChatMemory {

    private final String BASE_DIR;
    private static final Kryo kryo = new Kryo();

    static {
        kryo.setRegistrationRequired(false);
        // 设置实例化策略以兼容没有无参构造函数的类
        kryo.setInstantiatorStrategy(new StdInstantiatorStrategy());
    }

    /**
     * 构造函数：初始化基于文件存储的聊天记忆管理器，并确保基础目录存在。
     *
     * @param dir 文件存储的基础路径
     */
    public FileBasedChatMemory(String dir) {
        this.BASE_DIR = dir;
        File baseDir = new File(dir);
        if (!baseDir.exists()) {
            baseDir.mkdirs();
        }
    }

    /**
     * 向指定会话中添加一条消息。
     *
     * @param conversationId 会话唯一标识符
     * @param message 要添加的消息对象
     */
//    @Override
//    public void add(String conversationId, Message message) {
//        saveConversation(conversationId,List.of(message));
//    }

    /**
     * 向指定会话中批量添加多条消息。
     *
     * @param conversationId 会话唯一标识符
     * @param messages 要添加的消息列表
     */
    @Override
    public void add(String conversationId, List<Message> messages) {
        List<Message> messageList = getOrCreateConversation(conversationId);
        messageList.addAll(messages);
        saveConversation(conversationId, messageList);
    }

    /**
     * 获取指定会话中的最近 N 条消息。
     *
     * @param conversationId 会话唯一标识符
     * @param lastN 需要获取的最新消息数量
     * @return 最近的 N 条消息组成的列表
     */
    @Override
    public List<Message> get(String conversationId, int lastN) {
        List<Message> allMessages = getOrCreateConversation(conversationId);
        return allMessages.stream()
                .skip(Math.max(0, allMessages.size() - lastN))// 计算起始位置并跳过前面的消息
                .toList();
    }

    /**
     * 清除指定会话的所有历史消息（即删除对应的持久化文件）。
     *
     * @param conversationId 会话唯一标识符
     */
    @Override
    public void clear(String conversationId) {
        File file = getConversationFile(conversationId);
        if (file.exists()) {
            file.delete();
        }
    }

    /**
     * 获取或创建一个会话消息列表。如果对应文件已存在则读取反序列化；否则返回一个新的空列表。
     *
     * @param conversationId 会话唯一标识符
     * @return 当前会话的消息列表
     */
    private List<Message> getOrCreateConversation(String conversationId) {
        File file = getConversationFile(conversationId);
        List<Message> messages = new ArrayList<>();
        if (file.exists()) {
            try (Input input = new Input(new FileInputStream(file))) {
                messages = kryo.readObject(input, ArrayList.class);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return messages;
    }

    /**
     * 将给定的会话消息列表序列化并保存至磁盘文件。
     *
     * @param conversationId 会话唯一标识符
     * @param messages 要保存的消息列表
     */
    private void saveConversation(String conversationId, List<Message> messages) {
        File file = getConversationFile(conversationId);
        try (Output output = new Output(new FileOutputStream(file))) {
            kryo.writeObject(output, messages);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 根据会话 ID 构建其对应的持久化文件路径。
     *
     * @param conversationId 会话唯一标识符
     * @return 表示该会话数据的文件对象
     */
    private File getConversationFile(String conversationId) {
        return new File(BASE_DIR, conversationId + ".kryo");
    }
}
