<template>
  <div class="ai-chat-container">
    <h2 class="page-title">AI聊天</h2>
    
    <!-- 聊天窗口 -->
    <el-card class="chat-card">
      <!-- 聊天记录 -->
      <div class="chat-messages" ref="messagesContainer">
        <!-- 系统提示 -->
        <div class="system-message">
          <el-alert
            title="提示"
            type="info"
            :closable="false"
            show-icon
          >
            您可以询问关于图片的问题，AI会基于图片内容和OCR结果进行回答
          </el-alert>
        </div>
        
        <!-- 聊天消息列表 -->
        <ChatMessage 
          v-for="message in messages" 
          :key="message.id" 
          :message="message" 
        />
        
        <!-- 正在输入 -->
        <div v-if="isTyping" class="typing-indicator">
          <el-avatar icon="ChatDotRound" :size="32" />
          <span>AI正在输入...</span>
        </div>
      </div>
      
      <!-- 输入框 -->
      <div class="chat-input-container">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="2"
          placeholder="请输入您的问题..."
          @keyup.enter.ctrl="handleSend"
          resize="none"
        >
          <template #append>
            <el-button 
              type="primary" 
              @click="handleSend" 
              :disabled="!inputMessage.trim() || isTyping"
              :loading="isTyping"
            >
              <el-icon><Send /></el-icon>
              发送
            </el-button>
          </template>
        </el-input>
        <div class="input-hint">
          按 Ctrl + Enter 发送消息
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue';
import { ElMessage } from 'element-plus';
import { Send, ChatDotRound } from '@element-plus/icons-vue';
import ChatMessage from '../components/ChatMessage.vue';
import { aiApi } from '../services/api';

// 聊天消息类型
interface Message {
  id: string;
  content: string;
  sender: 'user' | 'ai';
  timestamp: Date;
}

const messagesContainer = ref<HTMLElement | null>(null);
const inputMessage = ref('');
const messages = ref<Message[]>([]);
const isTyping = ref(false);

// 发送消息
const handleSend = async () => {
  if (!inputMessage.value.trim() || isTyping.value) {
    return;
  }
  
  const userMessage: Message = {
    id: Date.now().toString(),
    content: inputMessage.value.trim(),
    sender: 'user',
    timestamp: new Date()
  };
  
  // 添加用户消息
  messages.value.push(userMessage);
  const userInput = inputMessage.value.trim();
  inputMessage.value = '';
  
  // 滚动到底部
  await nextTick();
  scrollToBottom();
  
  // 模拟AI响应
  isTyping.value = true;
  
  try {
    // 调用AI API
    const response = await aiApi.chat(userInput);
    
    const aiMessage: Message = {
      id: (Date.now() + 1).toString(),
      content: response.content || '抱歉，我无法回答这个问题',
      sender: 'ai',
      timestamp: new Date()
    };
    
    messages.value.push(aiMessage);
  } catch (error: any) {
    console.error('AI聊天失败:', error);
    ElMessage.error(error.response?.data?.message || 'AI聊天失败，请稍后重试');
  } finally {
    isTyping.value = false;
    
    // 滚动到底部
    await nextTick();
    scrollToBottom();
  }
};

// 滚动到底部
const scrollToBottom = () => {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight;
  }
};

// 页面挂载时滚动到底部
onMounted(() => {
  scrollToBottom();
});
</script>

<style scoped>
.ai-chat-container {
  max-width: 800px;
  margin: 0 auto;
}

.page-title {
  font-size: 24px;
  margin-bottom: 20px;
  color: #303133;
}

.chat-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  height: 600px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #fafafa;
  border-bottom: 1px solid #ebeef5;
}

.system-message {
  margin-bottom: 20px;
}

.typing-indicator {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 10px 0;
  color: #606266;
}

.chat-input-container {
  padding: 20px;
  background-color: white;
}

.input-hint {
  font-size: 12px;
  color: #909399;
  text-align: right;
  margin-top: 5px;
}

/* 自定义滚动条 */
.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>