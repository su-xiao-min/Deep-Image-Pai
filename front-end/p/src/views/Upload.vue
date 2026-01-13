<!-- src/views/Upload.vue -->
<!-- 图片上传页面 -->

<template>
  <div class="upload-page">
    <el-card>
      <h2 class="page-title">上传文物图像</h2>

      <!-- 步骤条 -->
      <el-steps :active="currentStep" align-center class="steps">
        <el-step title="选择文件" />
        <el-step title="填写元数据" />
        <el-step title="上传中" />
        <el-step title="完成" />
      </el-steps>

      <!-- 步骤 1：选择文件 -->
      <div v-if="currentStep === 0" class="step-content">
        <el-upload
          ref="uploadRef"
          :auto-upload="false"
          :on-change="handleFileChange"
          :limit="1"
          accept="image/jpeg,image/png"
          drag
        >
          <el-icon class="el-icon--upload"><upload-filled /></el-icon>
          <div class="el-upload__text">
            拖拽文件到此处或 <em>点击上传</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">
              仅支持 JPG/PNG 格式，建议文件大小不超过 50MB
            </div>
          </template>
        </el-upload>

        <div v-if="selectedFile" class="file-preview">
          <el-image
            :src="previewUrl"
            fit="contain"
            style="max-width: 300px; max-height: 300px"
          />
          <p class="file-name">{{ selectedFile.name }}</p>
          <p class="file-size">{{ formatFileSize(selectedFile.size) }}</p>
        </div>

        <div class="button-group">
          <el-button
            type="primary"
            :disabled="!selectedFile"
            @click="nextStep"
          >
            下一步
          </el-button>
        </div>
      </div>

      <!-- 步骤 2：填写元数据 -->
      <div v-if="currentStep === 1" class="step-content">
        <MetadataForm v-model="metadata" />

        <div class="button-group">
          <el-button @click="prevStep">上一步</el-button>
          <el-button type="primary" :loading="uploading" @click="startUpload">
            开始上传
          </el-button>
        </div>
      </div>

      <!-- 步骤 3：上传中 -->
      <div v-if="currentStep === 2" class="step-content">
        <el-progress :percentage="uploadProgress" :status="uploadStatus" />

        <p class="upload-status-text">
          {{ uploadStatusText }}
        </p>

        <el-skeleton v-if="uploadProgress === 100" :rows="3" animated />
      </div>

      <!-- 步骤 4：完成 -->
      <div v-if="currentStep === 3" class="step-content">
        <el-result
          icon="success"
          title="上传成功"
          sub-title="图像已提交，正在进行 OCR 解析和索引处理"
        >
          <template #extra>
            <el-button type="primary" @click="reset">继续上传</el-button>
            <el-button @click="$router.push('/list')">查看图像列表</el-button>
          </template>
        </el-result>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import { generatePresignedUrl, confirmUpload, submitMetadata } from '@/api/image'
import { uploadToOss, extractFinalUrl } from '@/utils/upload'
import type { ImageMetadata } from '@/api/types'
import MetadataForm from '@/components/MetadataForm.vue'

const router = useRouter()
const currentStep = ref(0)
const selectedFile = ref<File | null>(null)
const previewUrl = ref('')
const uploadProgress = ref(0)
const uploadStatus = ref<'success' | 'exception' | ''>('')
const uploading = ref(false)
const uploadStatusText = ref('正在上传图片到 OSS...')

const metadata = ref<ImageMetadata>({
  image_id: '',
  url: '',
  title: '',
  dynasty: '',
  themes: [],
  author: ''
})

const handleFileChange = (file: any) => {
  selectedFile.value = file.raw
  previewUrl.value = URL.createObjectURL(file.raw)
}

const nextStep = () => {
  currentStep.value++
}

const prevStep = () => {
  currentStep.value--
}

const formatFileSize = (bytes: number) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i]
}

const startUpload = async () => {
  // 校验元数据
  if (!metadata.value.title) {
    ElMessage.error('请输入图片标题')
    return
  }

  if (!selectedFile.value) {
    ElMessage.error('请选择要上传的文件')
    return
  }

  uploading.value = true
  currentStep.value = 2

  try {
    // 1. 获取预签名 URL
    uploadStatusText.value = '正在获取预签名 URL...'
    const presignData = await generatePresignedUrl(
      selectedFile.value.name,
      selectedFile.value.type
    )

    metadata.value.image_id = presignData.image_id

    // 2. 上传到 OSS
    uploadStatusText.value = '正在上传图片到 OSS...'
    await uploadToOss(presignData, selectedFile.value, (progress) => {
      uploadProgress.value = progress
    })

    uploadProgress.value = 100
    uploadStatus.value = 'success'

    // 提取最终 URL
    metadata.value.url = extractFinalUrl(presignData.upload_url)

    // 3. 确认上传
    uploadStatusText.value = '正在确认上传...'
    await confirmUpload(presignData.image_id)

    // 4. 提交元数据
    uploadStatusText.value = '正在提交元数据...'
    await submitMetadata(metadata.value)

    // 5. 上传完成
    currentStep.value = 3
  } catch (error: any) {
    console.error('上传失败:', error)
    ElMessage.error('上传失败：' + (error.message || '未知错误'))
    uploadStatus.value = 'exception'
    uploadStatusText.value = '上传失败：' + (error.message || '未知错误')

    // 3 秒后返回上一步，允许重试
    setTimeout(() => {
      currentStep.value = 1
      uploadProgress.value = 0
      uploadStatus.value = ''
      uploading.value = false
    }, 3000)
  } finally {
    uploading.value = false
  }
}

const reset = () => {
  currentStep.value = 0
  selectedFile.value = null
  previewUrl.value = ''
  uploadProgress.value = 0
  uploadStatus.value = ''
  uploading.value = false
  uploadStatusText.value = '正在上传图片到 OSS...'
  metadata.value = {
    image_id: '',
    url: '',
    title: '',
    dynasty: '',
    themes: [],
    author: ''
  }
}
</script>

<style scoped>
.upload-page {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.page-title {
  margin-bottom: 30px;
  color: #303133;
}

.steps {
  margin-bottom: 40px;
}

.step-content {
  margin-top: 30px;
  text-align: center;
}

.file-preview {
  margin: 20px 0;
  padding: 20px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.file-name {
  margin-top: 10px;
  font-weight: 600;
  color: #303133;
}

.file-size {
  margin-top: 5px;
  font-size: 14px;
  color: #909399;
}

.button-group {
  margin-top: 20px;
  display: flex;
  justify-content: center;
  gap: 10px;
}

.upload-status-text {
  margin-top: 20px;
  font-size: 14px;
  color: #606266;
}
</style>
