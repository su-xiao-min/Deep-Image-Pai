<!-- src/views/Home.vue -->
<!-- 图像列表页面 - 小红书风格瀑布流布局 -->

<template>
  <div class="home-container">
    <div class="xhs-container">
      <!-- 页面头部 -->
      <div class="page-header">
        <div class="header-left">
          <h1 class="page-title">
            <span class="title-icon">📸</span>
            图像列表
          </h1>
          <p class="page-subtitle">发现和探索精美的文物图像</p>
        </div>
        <button class="xhs-btn" @click="$router.push('/upload')">
          <span>✨</span>
          <span>上传图像</span>
        </button>
      </div>

      <!-- 状态筛选器 -->
      <div class="filter-section">
        <div class="filter-label">状态筛选：</div>
        <div class="filter-tabs">
          <button
            v-for="option in statusOptions"
            :key="option.value"
            class="filter-tab"
            :class="{ active: selectedStatus === option.value }"
            @click="handleStatusChange(option.value)"
          >
            {{ option.label }}
          </button>
        </div>
      </div>

      <!-- 加载骨架屏 -->
      <div v-if="loading" class="skeleton-grid">
        <div
          v-for="i in 8"
          :key="i"
          class="skeleton-card"
          :style="{ height: `${200 + Math.random() * 150}px` }"
        >
          <div class="loading-skeleton"></div>
        </div>
      </div>

      <!-- 瀑布流图像网格 -->
      <div v-else-if="images.length > 0" class="masonry-grid">
        <ImageCard
          v-for="image in images"
          :key="image.image_id"
          :image="image"
          @click="viewDetail(image.image_id)"
        />
      </div>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <div class="empty-icon">🎨</div>
        <h3 class="empty-title">暂无图像</h3>
        <p class="empty-description">
          {{ selectedStatus ? '该状态下暂无图像' : '还没有上传任何图像' }}
        </p>
        <button v-if="!selectedStatus" class="xhs-btn" @click="$router.push('/upload')">
          <span>📤</span>
          <span>开始上传</span>
        </button>
        <button v-else class="xhs-btn secondary" @click="handleStatusChange('')">
          <span>🔄</span>
          <span>查看全部</span>
        </button>
      </div>

      <!-- 分页器 -->
      <div v-if="images.length > 0" class="pagination-wrapper">
        <div class="pagination-info">
          <span class="pagination-text">
            共 <strong>{{ total }}</strong> 张图像
          </span>
        </div>
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[12, 24, 48, 96]"
          :total="total"
          layout="sizes, prev, pager, next"
          @current-change="loadImages"
          @size-change="loadImages"
          class="custom-pagination"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getImageList } from '@/api/image'
import type { ImageDetail, ResourceStatus } from '@/api/types'
import ImageCard from '@/components/ImageCard.vue'

const router = useRouter()
const images = ref<ImageDetail[]>([])
const currentPage = ref(1)
const pageSize = ref(24)
const total = ref(0)
const loading = ref(false)
const selectedStatus = ref<ResourceStatus | ''>('')

const statusOptions = [
  { label: '全部', value: '' },
  { label: '✅ 可用', value: 'AVAILABLE' },
  { label: '⏳ 处理中', value: 'READY_FOR_OCR' },
  { label: '❌ 失败', value: 'FAILED' }
]

const loadImages = async () => {
  loading.value = true
  try {
    const data = await getImageList({
      page: currentPage.value,
      size: pageSize.value,
      status: selectedStatus.value || undefined
    })

    // 确保数据存在后再赋值
    if (data && data.results) {
      images.value = data.results
      total.value = data.total || 0
    } else {
      images.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载图像列表失败', error)
    // 发生错误时清空数据
    images.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleStatusChange = (status: ResourceStatus | '') => {
  selectedStatus.value = status
  currentPage.value = 1
  loadImages()
}

const viewDetail = (imageId: string) => {
  router.push(`/image/${imageId}`)
}

onMounted(() => {
  loadImages()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  padding-top: 80px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--border-color);
}

.header-left {
  flex: 1;
}

.page-title {
  margin: 0 0 8px;
  font-size: 32px;
  font-weight: 600;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  font-size: 36px;
}

.page-subtitle {
  margin: 0;
  font-size: 15px;
  color: var(--text-secondary);
  line-height: 1.5;
}

.filter-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding: 16px 20px;
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
}

.filter-label {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
  white-space: nowrap;
}

.filter-tabs {
  display: flex;
  gap: 8px;
  flex: 1;
  flex-wrap: wrap;
}

.filter-tab {
  padding: 6px 16px;
  border: none;
  background: var(--bg-color);
  color: var(--text-secondary);
  border-radius: var(--radius-lg);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.filter-tab:hover {
  background: rgba(255, 36, 66, 0.08);
  color: var(--primary-color);
}

.filter-tab.active {
  background: var(--primary-color);
  color: white;
  box-shadow: var(--shadow-sm);
}

/* 骨架屏网格 */
.skeleton-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.skeleton-card {
  border-radius: var(--radius-lg);
  overflow: hidden;
}

/* 瀑布流布局 */
.masonry-grid {
  column-count: 4;
  column-gap: 20px;
  margin-bottom: 32px;
}

@media (max-width: 1400px) {
  .masonry-grid {
    column-count: 3;
  }
}

@media (max-width: 1024px) {
  .masonry-grid {
    column-count: 2;
  }
}

@media (max-width: 640px) {
  .masonry-grid {
    column-count: 1;
  }
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 20px;
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-title {
  margin: 0 0 8px;
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
}

.empty-description {
  margin: 0 0 24px;
  font-size: 14px;
  color: var(--text-secondary);
}

/* 分页器 */
.pagination-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0;
  gap: 20px;
  flex-wrap: wrap;
}

.pagination-info {
  display: flex;
  align-items: center;
}

.pagination-text {
  font-size: 14px;
  color: var(--text-secondary);
}

.pagination-text strong {
  color: var(--primary-color);
  font-size: 16px;
  margin: 0 4px;
}

.custom-pagination {
  flex: 1;
  display: flex;
  justify-content: flex-end;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 16px;
  }

  .page-title {
    font-size: 24px;
  }

  .title-icon {
    font-size: 28px;
  }

  .filter-section {
    flex-direction: column;
    align-items: flex-start;
  }

  .filter-tabs {
    width: 100%;
  }

  .filter-tab {
    flex: 1;
    text-align: center;
  }

  .skeleton-grid {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 16px;
  }

  .pagination-wrapper {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .custom-pagination {
    justify-content: center;
  }
}
</style>
