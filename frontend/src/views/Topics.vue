<template>
  <div class="app-container">
    <AppHeader />
    
    <div class="main-content">
      <div class="container">
        <div class="tabs-section card">
          <el-tabs v-model="activeTab" @tab-change="handleTabChange">
            <el-tab-pane label="热门话题" name="hot" />
            <el-tab-pane label="搜索话题" name="search" />
          </el-tabs>
        </div>
        
        <div v-if="activeTab === 'search'" class="search-section card">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索话题"
            :prefix-icon="Search"
            size="large"
            @keyup.enter="searchTopics"
          >
            <template #append>
              <el-button type="primary" @click="searchTopics">搜索</el-button>
            </template>
          </el-input>
        </div>
        
        <div v-if="loading" class="loading-more">
          <el-icon class="is-loading"><Loading /></el-icon>
          加载中...
        </div>
        
        <div v-else-if="topics.length === 0" class="empty-state">
          <el-icon size="64" color="#ddd"><Collection /></el-icon>
          <p class="empty-text">
            {{ activeTab === 'search' ? '没有找到相关话题' : '暂无热门话题' }}
          </p>
        </div>
        
        <div v-else class="topics-list">
          <div
            v-for="topic in topics"
            :key="topic.id"
            class="topic-card card"
            @click="goToTopicDetail(topic.id)"
          >
            <div class="topic-icon">
              <el-icon size="32"><Collection /></el-icon>
            </div>
            
            <div class="topic-info">
              <h3 class="topic-name">#{{ topic.name }}</h3>
              <p class="topic-desc" v-if="topic.description">{{ topic.description }}</p>
              <div class="topic-stats">
                <span>{{ topic.postCount || 0 }} 内容</span>
                <span>{{ topic.followCount || 0 }} 关注</span>
              </div>
            </div>
            
            <div class="topic-action">
              <el-button
                v-if="isLoggedIn"
                :type="topic.isFollowed ? '' : 'primary'"
                size="small"
                @click.stop="toggleFollow(topic)"
              >
                {{ topic.isFollowed ? '已关注' : '关注' }}
              </el-button>
            </div>
          </div>
        </div>
        
        <div v-if="hasMore && !loading" class="loading-more">
          <el-button type="text" @click="loadMore">加载更多</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { topicApi, postApi } from '@/api'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeTab = ref('hot')
const topics = ref([])
const loading = ref(false)
const hasMore = ref(true)
const page = ref(1)
const size = ref(20)
const searchKeyword = ref('')

const isLoggedIn = computed(() => userStore.isLoggedIn)

const fetchHotTopics = async (reset = false) => {
  if (reset) {
    page.value = 1
    topics.value = []
    hasMore.value = true
  }
  
  if (loading.value || !hasMore.value) return
  
  loading.value = true
  
  try {
    const res = await topicApi.getHot(page.value, size.value)
    const newTopics = res.data?.records || []
    topics.value = [...topics.value, ...newTopics]
    hasMore.value = newTopics.length === size.value
    if (hasMore.value) page.value++
  } catch (error) {
    console.error('获取热门话题失败:', error)
  } finally {
    loading.value = false
  }
}

const searchTopics = async (reset = false) => {
  if (reset) {
    page.value = 1
    topics.value = []
    hasMore.value = true
  }
  
  if (loading.value || !hasMore.value) return
  if (!searchKeyword.value.trim()) return
  
  loading.value = true
  
  try {
    const res = await topicApi.search(searchKeyword.value.trim(), page.value, size.value)
    const newTopics = res.data?.records || []
    topics.value = [...topics.value, ...newTopics]
    hasMore.value = newTopics.length === size.value
    if (hasMore.value) page.value++
  } catch (error) {
    console.error('搜索话题失败:', error)
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  if (activeTab.value === 'hot') {
    fetchHotTopics(true)
  }
}

const loadMore = () => {
  if (activeTab.value === 'hot') {
    fetchHotTopics()
  } else {
    searchTopics()
  }
}

const toggleFollow = async (topic) => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  try {
    if (topic.isFollowed) {
      await topicApi.unfollow(topic.id)
      topic.isFollowed = false
      if (topic.followCount > 0) topic.followCount--
    } else {
      await topicApi.follow(topic.id)
      topic.isFollowed = true
      topic.followCount = (topic.followCount || 0) + 1
    }
    ElMessage.success(topic.isFollowed ? '关注成功' : '已取消关注')
  } catch (error) {
    console.error('关注话题失败:', error)
  }
}

const goToTopicDetail = (topicId) => {
  router.push(`/home?topicId=${topicId}`)
}

onMounted(() => {
  fetchHotTopics()
})
</script>

<style scoped lang="scss">
.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 16px;
}

.tabs-section {
  margin: 16px 0;
  
  :deep(.el-tabs__header) {
    margin: 0;
    padding: 0 16px;
  }
  
  :deep(.el-tabs__nav-wrap::after) {
    display: none;
  }
  
  :deep(.el-tabs__item) {
    font-weight: 500;
    height: 50px;
    line-height: 50px;
  }
  
  :deep(.el-tabs__active-bar) {
    background-color: #ff2442;
  }
}

.search-section {
  padding: 20px;
  margin-bottom: 16px;
}

.topics-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.topic-card {
  display: flex;
  align-items: center;
  padding: 16px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  }
  
  .topic-icon {
    width: 60px;
    height: 60px;
    border-radius: 12px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    display: flex;
    justify-content: center;
    align-items: center;
    color: #fff;
    flex-shrink: 0;
  }
  
  .topic-info {
    flex: 1;
    margin-left: 16px;
    
    .topic-name {
      font-size: 16px;
      font-weight: 600;
      color: #333;
      margin-bottom: 6px;
    }
    
    .topic-desc {
      font-size: 13px;
      color: #666;
      margin-bottom: 8px;
      line-height: 1.4;
    }
    
    .topic-stats {
      font-size: 12px;
      color: #999;
      
      span {
        margin-right: 16px;
      }
    }
  }
  
  .topic-action {
    flex-shrink: 0;
  }
}

.loading-more {
  text-align: center;
  padding: 30px;
  color: #999;
}
</style>
