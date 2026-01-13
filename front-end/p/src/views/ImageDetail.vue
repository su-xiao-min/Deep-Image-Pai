<!-- src/views/ImageDetail.vue -->
<!-- 图像详情页面 -->

<template>
  <div class="image-detail-page">
    <el-page-header @back="$router.back()" class="page-header" />

    <el-card v-if="image" class="detail-card" :loading="loading">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="24" :md="12" :lg="12">
          <div class="image-container">
            <el-image
              :src="image.image_url"
              :preview-src-list="[image.image_url]"
              fit="contain"
              style="width: 100%; max-height: 600px"
            >
              <template #error>
                <div class="image-error">
                  <el-icon><picture-filled /></el-icon>
                  <span>加载失败</span>
                </div>
              </template>
            </el-image>
          </div>
        </el-col>

        <el-col :xs="24" :sm="24" :md="12" :lg="12">
          <div class="info-container">
            <h2 class="image-title">{{ image.title }}</h2>

            <el-descriptions :column="1" border class="info-descriptions">
              <el-descriptions-item label="图片 ID">
                {{ image.image_id }}
              </el-descriptions-item>
              <el-descriptions-item label="朝代">
                {{ image.dynasty || '未知' }}
              </el-descriptions-item>
              <el-descriptions-item label="作者">
                {{ image.author || '佚名' }}
              </el-descriptions-item>
              <el-descriptions-item label="主题标签">
                <div v-if="image.themes && image.themes.length" class="themes">
                  <el-tag
                    v-for="theme in image.themes"
                    :key="theme"
                    type="info"
                    style="margin-right: 5px"
                  >
                    {{ theme }}
                  </el-tag>
                </div>
                <span v-else>无</span>
              </el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="statusType">
                  {{ statusText }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="创建时间">
                {{ formatDate(image.created_at) }}
              </el-descriptions-item>
              <el-descriptions-item label="更新时间" v-if="image.updated_at !== image.created_at">
                {{ formatDate(image.updated_at) }}
              </el-descriptions-item>
            </el-descriptions>

            <div v-if="image.raw_ocr_detail" class="ocr-detail">
              <h3 class="ocr-title">OCR 解析结果</h3>
              <div class="ocr-content">
                {{ image.raw_ocr_detail }}
              </div>
            </div>
            <div v-else class="ocr-detail">
              <el-alert
                title="OCR 解析中"
                type="info"
                description="图像正在处理中，OCR 结果稍后更新"
                :closable="false"
                show-icon
              />
            </div>

            <div class="action-buttons">
              <el-button type="primary" @click="downloadImage">
                下载图片
              </el-button>
              <el-button @click="$router.back()">
                返回列表
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-skeleton v-else-if="loading" :rows="10" animated />

    <el-result
      v-else
      icon="error"
      title="图像不存在"
      sub-title="图像不存在或已被删除"
    >
      <template #extra>
        <el-button type="primary" @click="$router.back()">返回列表</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { PictureFilled } from '@element-plus/icons-vue'
import { getImageDetail } from '@/api/image'
import type { ImageDetail } from '@/api/types'

const route = useRoute()
const image = ref<ImageDetail | null>(null)
const loading = ref(false)

const statusType = computed(() => {
  const typeMap: Record<string, any> = {
    AVAILABLE: 'success',
    READY_FOR_OCR: 'warning',
    FAILED: 'danger',
    CREATED: 'info',
    UPLOADED_NO_METADATA: 'primary'
  }
  return typeMap[image.value?.resource_status || ''] || 'info'
})

const statusText = computed(() => {
  const statusMap: Record<string, string> = {
    CREATED: '已创建',
    UPLOADED_NO_METADATA: '待填写元数据',
    READY_FOR_OCR: '处理中',
    AVAILABLE: '可用',
    FAILED: '失败',
    DELETED: '已删除'
  }
  return statusMap[image.value?.resource_status || ''] || '未知'
})

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const downloadImage = () => {
  if (image.value) {
    window.open(image.value.image_url, '_blank')
  }
}

onMounted(async () => {
  loading.value = true
  try {
    const imageId = route.params.id as string
    image.value = await getImageDetail(imageId)
  } catch (error) {
    console.error('加载图像详情失败', error)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.image-detail-page {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.detail-card {
  margin-top: 20px;
}

.image-container {
  text-align: center;
  padding: 20px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.image-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
  color: #909399;
}

.image-error .el-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.info-container {
  padding: 20px;
}

.image-title {
  margin: 0 0 20px;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.info-descriptions {
  margin-bottom: 20px;
}

.themes {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.ocr-detail {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.ocr-title {
  margin: 0 0 10px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.ocr-content {
  white-space: pre-wrap;
  word-wrap: break-word;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.action-buttons {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}
</style>
