<template>
  <div class="chat-message" :class="`chat-message--${message.sender}`">
    <!-- 头像 -->
    <el-avatar 
      :icon="message.sender === 'user' ? 'User' : 'ChatDotRound'" 
      :size="32"
      class="message-avatar"
    />
    
    <!-- 消息内容 -->
    <div class="message-content">
      <!-- 发送者名称 -->
      <div class="message-sender">
        {{ message.sender === 'user' ? '我' : 'AI' }}
        <span class="message-time">{{ formatTime(message.timestamp) }}</span>
      </div>
      
      <!-- 消息文本 -->
      <div class="message-text" v-if="message.sender === 'user'">
        {{ message.content }}
      </div>
      
      <!-- AI消息，支持Markdown -->
      <div class="message-text ai-message" v-else v-html="renderedContent"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import MarkdownIt from 'markdown-it';

// 聊天消息类型
interface Message {
  id: string;
  content: string;
  sender: 'user' | 'ai';
  timestamp: Date;
}

// Props
const props = defineProps<{
  message: Message;
}>();

// Markdown渲染器
const md = new MarkdownIt({
  html: false,
  linkify: true,
  typographer: true
});

// 渲染Markdown内容
const renderedContent = computed(() => {
  return md.render(props.message.content);
});

// 格式化时间
const formatTime = (date: Date) => {
  return new Date(date).toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  });
};
</script>

<style scoped>
.chat-message {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  align-items: flex-start;
}

.chat-message--user {
  flex-direction: row-reverse;
}

.message-avatar {
  margin-top: 5px;
}

.message-content {
  max-width: 70%;
}

.chat-message--user .message-content {
  text-align: right;
}

.message-sender {
  font-size: 12px;
  color: #606266;
  margin-bottom: 5px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-message--user .message-sender {
  flex-direction: row-reverse;
}

.message-time {
  font-size: 10px;
  color: #909399;
}

.message-text {
  background-color: white;
  padding: 12px 16px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  line-height: 1.5;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.chat-message--user .message-text {
  background-color: #409eff;
  color: white;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.ai-message {
  font-size: 14px;
}

.ai-message h1,
.ai-message h2,
.ai-message h3 {
  font-size: 16px;
  font-weight: bold;
  margin: 10px 0;
}

.ai-message ul,
.ai-message ol {
  padding-left: 20px;
  margin: 10px 0;
}

.ai-message li {
  margin: 5px 0;
}

.ai-message code {
  background-color: #f0f0f0;
  padding: 2px 4px;
  border-radius: 3px;
  font-family: monospace;
  font-size: 12px;
}

.ai-message pre {
  background-color: #f0f0f0;
  padding: 10px;
  border-radius: 5px;
  overflow-x: auto;
  margin: 10px 0;
}

.ai-message pre code {
  background-color: transparent;
  padding: 0;
}

.ai-message blockquote {
  border-left: 4px solid #409eff;
  padding-left: 10px;
  margin: 10px 0;
  color: #606266;
  font-style: italic;
}
</style>