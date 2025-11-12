package com.dsi.aiagent.service;

import com.dsi.aiagent.tools.CalculatorTool;
import com.dsi.aiagent.tools.CsvAnalyzerTool;
import com.dsi.aiagent.tools.FileReaderTool;
import com.dsi.aiagent.tools.RagTool;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AiAgentService {

    private final Assistant assistant;

    @Autowired
    public AiAgentService(ChatLanguageModel chatModel,
                          CalculatorTool calculatorTool,
                          FileReaderTool fileReaderTool,
                          CsvAnalyzerTool csvAnalyzerTool,
                          RagTool ragTool) {
        this.assistant = AiServices.builder(Assistant.class)
                .chatLanguageModel(chatModel)
                .tools(calculatorTool, fileReaderTool, csvAnalyzerTool, ragTool)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .build();
    }

    public String chat(String message) {
        return assistant.chat(message);
    }

    interface Assistant {
        String chat(String userMessage);
    }
}
