<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Connection, Select } from '@element-plus/icons-vue'
import { api } from '../api'

const loading = ref(false)
const form = reactive({
  apiBaseUrl: 'https://api.openai.com/v1',
  apiKey: '',
  modelName: 'gpt-4o-mini',
  temperature: 0.3
})

const load = async () => {
  const config = await api.getLlmConfig()
  if (config) {
    form.apiBaseUrl = config.apiBaseUrl
    form.modelName = config.modelName
    form.temperature = Number(config.temperature)
  }
}

const save = async () => {
  loading.value = true
  try {
    await api.saveLlmConfig(form)
    ElMessage.success('模型配置已保存')
  } finally {
    loading.value = false
  }
}

const test = async () => {
  loading.value = true
  try {
    await api.testLlm()
    ElMessage.success('模型连接正常')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <section class="page">
    <header class="page-header">
      <div>
        <span class="eyebrow">Settings</span>
        <h1 class="page-title">模型设置</h1>
        <p class="page-subtitle">配置 OpenAI-compatible 接口，前端不会直接保存或调用 API Key。</p>
      </div>
    </header>

    <div class="surface panel" style="max-width: 760px">
      <el-form class="editor-form" label-position="top">
        <el-form-item label="API Base URL">
          <el-input v-model="form.apiBaseUrl" placeholder="https://api.openai.com/v1" />
        </el-form-item>
        <el-form-item label="API Key">
          <el-input v-model="form.apiKey" type="password" show-password placeholder="保存后将由后端调用模型" />
        </el-form-item>
        <el-form-item label="Model Name">
          <el-input v-model="form.modelName" placeholder="gpt-4o-mini" />
        </el-form-item>
        <el-form-item label="Temperature">
          <el-slider v-model="form.temperature" :min="0" :max="1" :step="0.1" show-input />
        </el-form-item>
        <div class="toolbar">
          <el-button class="ghost-button" :icon="Connection" :loading="loading" @click="test">测试连接</el-button>
          <el-button class="action-button" :icon="Select" :loading="loading" @click="save">保存配置</el-button>
        </div>
      </el-form>
    </div>
  </section>
</template>
