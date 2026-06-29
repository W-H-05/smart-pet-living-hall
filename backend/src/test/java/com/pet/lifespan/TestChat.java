package com.pet.lifespan;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class TestChat {

    @Autowired
    DashScopeChatModel dashScopeChatModel;

    @Test
    public void test(){
        ChatClient chatClient = ChatClient.builder(dashScopeChatModel)
                .build();
        String content = chatClient.prompt()
                .user("请讲一篇小故事")
                .call()
                .content();
        System.out.println(content);
    }

}
