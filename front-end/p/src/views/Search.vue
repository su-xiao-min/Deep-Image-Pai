<!-- src/views/Search.vue -->
<!-- 图像检索页面 -->

<template>
  <div class="search-page">
    <el-card>
      <h2 class="page-title">图像检索</h2>

      <!-- 检索方式切换 -->
      <el-radio-group v-model="searchMode" @change="handleSearchModeChange" class="search-mode-switch">
        <el-radio-button label="field">字段检索</el-radio-button>
        <el-radio-button label="nl">自然语言检索</el-radio-button>
      </el-radio-group>

      <!-- 字段检索 -->
      <div v-if="searchMode === 'field'" class="search-form">
        <el-form :model="fieldSearchParams" inline>
          <el-form-item label="作者">
            <el-input
              v-model="fieldSearchParams.author"
              placeholder="请输入作者"
              clearable
              style="width: 200px"
            />
          </el-form-item>

          <el-form-item label="朝代">
            <el-select
              v-model="fieldSearchParams.dynasty"
              placeholder="请选择朝代"
              clearable
              style="width: 150px"
            >
              <el-option label="唐" value="唐" />
              <el-option label="宋" value="宋" />
              <el-option label="元" value="元" />
              <el-option label="明" value="明" />
              <el-option label="清" value="清" />
            </el-select>
          </el-form-item>

          <el-form-item label="主题">
            <el-input
              v-model="fieldSearchParams.themes"
              placeholder="请输入主题，如：山水"
              clearable
              style="width: 200px"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="handleFieldSearch">
              <el-icon><search /></el-icon>
              搜索
            </el-button>
            <el-button @click="resetFieldSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 自然语言检索 -->
      <div v-if="searchMode === 'nl'" class="search-form">
        <el-input
          v-model="nlSearchQuery"
          placeholder="请输入检索描述，如：描绘秋天山林的宋代山水画"
          @keyup.enter="handleNlSearch"
          clearable
        >
          <template #append>
            <el-button @click="handleNlSearch">
              <el-icon><search /></el-icon>
              搜索
            </el-button>
          </template>
        </el-input>

        <!-- 提示信息 -->
        <el-alert
          type="info"
          :closable="false"
          show-icon
          class="search-tip"
        >
          <template #title>
            <span>提示：自然语言检索仅展示前 100 条最相关的结果</span>
          </template>
        </el-alert>
      </div>

      <!-- 加载状态 -->
      <template v-if="loading">
        <div class="loading-container">
          <el-skeleton :rows="3" animated />
        </div>
      </template>

      <!-- 检索结果 -->
      <template v-else-if="results.length > 0">
        <div class="search-results" :key="'results-' + currentPage">
          <div class="results-header">
            <h3>检索结果（共 {{ total }} 条）</h3>
          </div>

          <el-row :gutter="20" class="results-grid">
            <el-col
              v-for="result in results"
              :key="result.image_id"
              :xs="24"
              :sm="12"
              :md="8"
              :lg="6"
            >
              <ImageCard :image="result" @click="viewDetail(result.image_id)" />
            </el-col>
          </el-row>

          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[12, 24, 48, 96]"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="handlePageChange"
            class="pagination"
          />
        </div>
      </template>

      <template v-else-if="hasSearched">
        <el-empty description="暂无检索结果" :key="'empty-' + currentPage">
          <el-button type="primary" @click="resetSearch">重新检索</el-button>
        </el-empty>
      </template>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { searchByFields, searchByNaturalLanguage } from '@/api/search'
import type { SearchResult } from '@/api/types'
import ImageCard from '@/components/ImageCard.vue'

const router = useRouter()
const searchMode = ref<'field' | 'nl'>('field')
const hasSearched = ref(false)
const loading = ref(false)
const results = ref<SearchResult[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)

const fieldSearchParams = ref({
  author: '',
  dynasty: '',
  themes: ''
})

const nlSearchQuery = ref('')

const handleSearchModeChange = () => {
  results.value = []
  hasSearched.value = false
  total.value = 0
  currentPage.value = 1
}

const handleFieldSearch = async () => {
  loading.value = true
  hasSearched.value = true
  try {
    // 处理主题参数：将字符串转换为数组（如果有内容）
    let themesArray: string[] | undefined = undefined
    if (fieldSearchParams.value.themes) {
      themesArray = fieldSearchParams.value.themes.split(',').map(theme => theme.trim()).filter(theme => theme)
    }
    
    const data = await searchByFields({
      author: fieldSearchParams.value.author || undefined,
      dynasty: fieldSearchParams.value.dynasty || undefined,
      themes: themesArray,
      page: currentPage.value,
      size: pageSize.value
    })
    results.value = data.results
    total.value = data.total
  } catch (error) {
    console.error('字段检索失败', error)
  } finally {
    loading.value = false
  }
}

const handleNlSearch = async () => {
  if (!nlSearchQuery.value.trim()) {
    return
  }

  loading.value = true
  hasSearched.value = true
  try {
    const data = await searchByNaturalLanguage({
      query: nlSearchQuery.value,
      page: currentPage.value,
      size: pageSize.value
    })
    results.value = data.results
    total.value = data.total
  } catch (error) {
    console.error('自然语言检索失败', error)
  } finally {
    loading.value = false
  }
}

const resetFieldSearch = () => {
  fieldSearchParams.value = {
    author: '',
    dynasty: '',
    themes: ''
  }
  results.value = []
  hasSearched.value = false
  total.value = 0
  currentPage.value = 1
}

const resetSearch = () => {
  if (searchMode.value === 'field') {
    resetFieldSearch()
  } else {
    nlSearchQuery.value = ''
    results.value = []
    hasSearched.value = false
    total.value = 0
    currentPage.value = 1
  }
}

const handlePageChange = () => {
  if (searchMode.value === 'field') {
    handleFieldSearch()
  } else {
    handleNlSearch()
  }
}

const viewDetail = (imageId: string) => {
  router.push(`/image/${imageId}`)
}
</script>

<style scoped>
.search-page {
  padding: 20px;
}

.page-title {
  margin-bottom: 20px;
  color: #303133;
}

.search-mode-switch {
  margin-bottom: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.search-tip {
  margin-top: 10px;
}

.loading-container {
  padding: 20px 0;
}

.search-results {
  margin-top: 20px;
}

.results-header {
  margin-bottom: 20px;
}

.results-header h3 {
  margin: 0;
  color: #303133;
  font-size: 18px;
}

.results-grid {
  margin-bottom: 20px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
