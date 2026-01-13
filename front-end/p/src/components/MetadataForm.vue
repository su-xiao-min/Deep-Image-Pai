<!-- src/components/MetadataForm.vue -->
<!-- 元数据表单组件 -->

<template>
  <el-form :model="formData" label-width="100px">
    <el-form-item label="标题" required>
      <el-input
        v-model="formData.title"
        placeholder="请输入图片标题"
        clearable
      />
    </el-form-item>

    <el-form-item label="朝代">
      <el-select
        v-model="formData.dynasty"
        placeholder="请选择朝代"
        clearable
      >
        <el-option label="唐" value="唐" />
        <el-option label="宋" value="宋" />
        <el-option label="元" value="元" />
        <el-option label="明" value="明" />
        <el-option label="清" value="清" />
      </el-select>
    </el-form-item>

    <el-form-item label="作者">
      <el-input
        v-model="formData.author"
        placeholder="请输入作者（如为佚名可不填）"
        clearable
      />
    </el-form-item>

    <el-form-item label="主题标签">
      <el-select
        v-model="formData.themes"
        multiple
        placeholder="请选择主题标签"
        clearable
        collapse-tags
        collapse-tags-tooltip
      >
        <el-option label="山水" value="山水" />
        <el-option label="花鸟" value="花鸟" />
        <el-option label="人物" value="人物" />
        <el-option label="田园" value="田园" />
        <el-option label="书法" value="书法" />
      </el-select>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { ImageMetadata } from '@/api/types'

const props = defineProps<{
  modelValue: ImageMetadata
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: ImageMetadata): void
}>()

const formData = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})
</script>

<style scoped>
/* 可以添加自定义样式 */
</style>
