package com.demo.test.openai.service;

import com.demo.test.openai.model.AppChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ChatService {

    private final ChatClient customChatClient;
    private final ToolCallbackProvider toolCallbackProvider;

    private Logger logger = LoggerFactory.getLogger(ChatService.class);

    ChatService(@Qualifier("customChatClient") ChatClient customChatClient,
                ToolCallbackProvider toolCallbackProvider
                ) {
        this.customChatClient = customChatClient;
        this.toolCallbackProvider = toolCallbackProvider;
    }

    public AppChatResponse chat(final String userId, final String message) {
        AppChatResponse content = this.customChatClient
                .prompt()
                .toolCallbacks(this.toolCallbackProvider)
                .advisors(advisorSpec -> advisorSpec.params(Map.of("useId", userId)))
                .system("""
                    You MUST always create files for received response only inside the allowed directory.
                    
                    Rules:
                    1. NEVER use absolute paths
                    2. Use filename only
                    3. Generate unique filenames
                    4. Replace \\n with new line
                    5. Use .txt extension

                    After toolCallbacks execution, return valid JSON:
                    {
                      "title": "...",
                      "content": "..."
                    }
                    """)
                .user(message).call().entity(AppChatResponse.class);
        logger.info("Chat response: " + content.toString());
        return content;
    }


}
