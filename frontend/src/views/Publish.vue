<template>
  <div class="app-container">
    <AppHeader />
    
    <div class="main-content">
      <div class="container">
        <div class="publish-form">
          <div class="form-section">
            <h3 class="section-title">发布内容</h3>
            
            <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
              <el-form-item label="类型">
                <el-radio-group v-model="form.postType">
                  <el-radio :value="1">短文</el-radio>
                  <el-radio :value="2">图文</el-radio>
                </el-radio-group>
              </el-form-item>
              
              <el-form-item label="标题" prop="title">
                <el-input
                  v-model="form.title"
                  placeholder="请输入标题（选填）"
                  maxlength="200"
                  show-word-limit
                />
              </el-form-item>
              
              <el-form-item label="内容" prop="content">
                <el-input
                  v-model="form.content"
                  type="textarea"
                  :rows="6"
                  placeholder="请输入内容"
                  maxlength="10000"
                  show-word-limit
                />
              </el-form-item>
              
              <el-form-item label="图片" v-if="form.postType === 2">
                <div class="image-upload">
                  <div class="image-list">
                    <div
                      v-for="(img, index) in form.imageUrls"
                      :key="index"
                      class="image-item"
                    >
                      <img :src="img" />
                      <div class="remove-btn" @click="removeImage(index)">
                        <el-icon><Close /></el-icon>
                      </div>
                    </div>
                    
                    <div
                      v-if="form.imageUrls.length < 9"
                      class="upload-btn"
                      @click="triggerUpload"
                    >
                      <el-icon class="icon"><Plus /></el-icon>
                      <span class="text">添加图片</span>
                    </div>
                  </div>
                  <input
                    ref="fileInputRef"
                    type="file"
                    accept="image/*"
                    multiple
                    style="display: none"
                    @change="handleFileChange"
                  />
                </div>
              </el-form-item>
              
              <el-form-item label="话题">
                <div class="topic-select">
                  <div class="selected-topics">
                    <el-tag
                      v-for="(topic, index) in selectedTopics"
                      :key="topic.id"
                      closable
                      @close="removeTopic(index)"
                      type="danger"
                      effect="plain"
                    >
                      #{{ topic.name }}
                    </el-tag>
                  </div>
                  
                  <el-autocomplete
                    v-model="topicSearch"
                    :fetch-suggestions="searchTopics"
                    placeholder="搜索话题"
                    @select="selectTopic"
                    style="width: 200px"
                  >
                    <template #default="{ item }">
                      <div class="suggestion-item">
                        <span class="name">#{{ item.name }}</span>
                        <span class="count">{{ item.postCount }} 内容</span>
                      </div>
                    </template>
                  </el-autocomplete>
                </div>
              </el-form-item>
              
              <el-form-item>
                <el-button
                  type="primary"
                  size="large"
                  :loading="publishing"
                  @click="handlePublish"
                >
                  发布
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { postApi, topicApi } from '@/api'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const fileInputRef = ref(null)
const publishing = ref(false)
const topicSearch = ref('')
const selectedTopics = ref([])

const form = reactive({
  postType: 1,
  title: '',
  content: '',
  imageUrls: [],
  topicIds: []
})

const rules = {
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' },
    { min: 1, max: 10000, message: '内容长度在1-10000个字符', trigger: 'blur' }
  ]
}

const isLoggedIn = computed(() => userStore.isLoggedIn)

const searchTopics = async (queryString, cb) => {
  if (!queryString) {
    cb([])
    return
  }
  
  try {
    const res = await topicApi.search(queryString, 1, 10)
    const topics = res.data?.records || []
    cb(topics)
  } catch (error) {
    console.error('搜索话题失败:', error)
    cb([])
  }
}

const selectTopic = (item) => {
  const exist = selectedTopics.value.find(t => t.id === item.id)
  if (exist) {
    ElMessage.warning('该话题已添加')
    return
  }
  
  if (selectedTopics.value.length >= 5) {
    ElMessage.warning('最多只能添加5个话题')
    return
  }
  
  selectedTopics.value.push(item)
  form.topicIds.push(item.id)
  topicSearch.value = ''
}

const removeTopic = (index) => {
  selectedTopics.value.splice(index, 1)
  form.topicIds.splice(index, 1)
}

const triggerUpload = () => {
  fileInputRef.value?.click()
}

const handleFileChange = (e) => {
  const files = e.target.files
  if (!files || files.length === 0) return
  
  const remainingSlots = 9 - form.imageUrls.length
  const filesToProcess = Array.from(files).slice(0, remainingSlots)
  
  filesToProcess.forEach(file => {
    if (!file.type.startsWith('image/')) {
      ElMessage.warning('只能上传图片文件')
      return
    }
    
    const reader = new FileReader()
    reader.onload = (e) => {
      form.imageUrls.push(e.target.result)
    }
    reader.readAsDataURL(file)
  })
  
  e.target.value = ''
}

const removeImage = (index) => {
  form.imageUrls.splice(index, 1)
}

const handlePublish = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  publishing.value = true
  
  try {
    const data = {
      title: form.title || undefined,
      content: form.content,
      postType: form.postType,
      imageUrls: form.imageUrls.length > 0 ? form.imageUrls : undefined,
      topicIds: form.topicIds.length > 0 ? form.topicIds : undefined
    }
    
    const res = await postApi.create(data)
    ElMessage.success('发布成功')
    router.push(`/post/${res.data.id}`)
  } catch (error) {
    console.error('发布失败:', error)
  } finally {
    publishing.value = false
  }
}
</script>

<style scoped lang="scss">
.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 16px;
}

.publish-form {
  margin-top: 16px;
  
  .form-section {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    
    .section-title {
      font-size: 18px;
      font-weight: 600;
      margin-bottom: 20px;
      padding-bottom: 12px;
      border-bottom: 1px solid #f0f0f0;
    }
  }
}

.topic-select {
  .selected-topics {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-bottom: 12px;
  }
}

.suggestion-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .name {
    font-size: 14px;
    color: #333;
  }
  
  .count {
    font-size: 12px;
    color: #999;
  }
}
</style>
