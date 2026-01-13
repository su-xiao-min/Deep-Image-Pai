<!-- src/components/ImageCard.vue -->
<!-- 图像卡片组件 - 小红书风格 -->

<template>
  <div class="image-card" @click="emit('click')">
    <div class="card-wrapper">
      <div class="image-container">
        <img
          :src="image.image_url"
          :alt="image.title"
          class="image"
          @error="handleImageError"
        />
        <div class="status-badge" :class="statusClass">
          {{ statusText }}
        </div>
        <div class="overlay">
          <div class="overlay-content">
            <span class="view-icon">👁️</span>
            <span>查看详情</span>
          </div>
        </div>
      </div>

      <div class="card-content">
        <h3 class="image-title">{{ image.title }}</h3>

        <div class="meta-info">
          <span v-if="image.dynasty" class="meta-item">
            <span class="icon">🏛️</span>
            {{ image.dynasty }}
          </span>
          <span v-if="image.author" class="meta-item">
            <span class="icon">👤</span>
            {{ image.author }}
          </span>
        </div>

        <div v-if="image.themes && image.themes.length" class="themes">
          <span
            v-for="theme in image.themes.slice(0, 3)"
            :key="theme"
            class="theme-tag"
          >
            #{{ theme }}
          </span>
          <span v-if="image.themes.length > 3" class="theme-more">
            +{{ image.themes.length - 3 }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import type { ImageDetail, ResourceStatus } from '@/api/types'

const props = defineProps<{
  image: ImageDetail
}>()

const emit = defineEmits<{
  (e: 'click'): void
}>()

const imageError = ref(false)

const statusClass = computed(() => {
  const status = (props.image.resource_status || 'AVAILABLE').toLowerCase()
  return `status-${status}`
})

const statusText = computed(() => {
  const status = props.image.resource_status || 'AVAILABLE'
  const statusMap: Record<string, string> = {
    CREATED: '已创建',
    UPLOADED_NO_METADATA: '待填写元数据',
    READY_FOR_OCR: '处理中',
    AVAILABLE: '可用',
    FAILED: '失败',
    DELETED: '已删除'
  }
  return statusMap[status] || '未知'
})

const handleImageError = () => {
  imageError.value = true
}
</script>

<style scoped>
.image-card {
  cursor: pointer;
  margin-bottom: 20px;
  break-inside: avoid;
  height: 100%;
}

.card-wrapper {
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid transparent;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.image-card:hover .card-wrapper {
  box-shadow: var(--shadow-lg);
  transform: translateY(-4px);
  border-color: rgba(255, 36, 66, 0.2);
}

.image-container {
  position: relative;
  width: 100%;
  overflow: hidden;
  background: linear-gradient(135deg, #f5f5f5 0%, #e8e8e8 100%);
}

.image {
  width: 100%;
  height: auto;
  display: block;
  transition: transform 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  min-height: 200px;
  object-fit: cover;
}

.image-card:hover .image {
  transform: scale(1.05);
}

.status-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 10px;
  border-radius: var(--radius-lg);
  font-size: 12px;
  color: white;
  font-weight: 500;
  backdrop-filter: blur(8px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  z-index: 2;
}

.status-available {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

.status-ready_for_ocr {
  background: linear-gradient(135deg, #e6a23c, #f0b857);
}

.status-failed {
  background: linear-gradient(135deg, #f56c6c, #f89898);
}

.status-created {
  background: linear-gradient(135deg, #909399, #a6a9ad);
}

.status-uploaded_no_metadata {
  background: linear-gradient(135deg, #409eff, #66b1ff);
}

.overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(
    to bottom,
    rgba(0, 0, 0, 0) 0%,
    rgba(0, 0, 0, 0.3) 100%
  );
  opacity: 0;
  transition: opacity 0.3s ease;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding-bottom: 20px;
}

.image-card:hover .overlay {
  opacity: 1;
}

.overlay-content {
  display: flex;
  align-items: center;
  gap: 6px;
  color: white;
  font-size: 14px;
  font-weight: 500;
  transform: translateY(10px);
  transition: transform 0.3s ease;
}

.image-card:hover .overlay-content {
  transform: translateY(0);
}

.view-icon {
  font-size: 18px;
}

.card-content {
  padding: 14px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.image-title {
  margin: 0 0 10px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.4;
  min-height: 42px;
}

.meta-info {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 10px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--text-secondary);
}

.meta-item .icon {
  font-size: 14px;
  opacity: 0.7;
}

.themes {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: auto;
}

.theme-tag {
  display: inline-block;
  padding: 3px 8px;
  background: rgba(255, 36, 66, 0.08);
  color: var(--primary-color);
  border-radius: var(--radius-md);
  font-size: 12px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.image-card:hover .theme-tag {
  background: rgba(255, 36, 66, 0.15);
  transform: scale(1.05);
}

.theme-more {
  display: inline-block;
  padding: 3px 8px;
  background: var(--bg-color);
  color: var(--text-tertiary);
  border-radius: var(--radius-md);
  font-size: 12px;
  font-weight: 500;
}
</style>
