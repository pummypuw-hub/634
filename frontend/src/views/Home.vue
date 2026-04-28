<template>
  <div class="app-container">
    <AppHeader />
    
    <div class="main-content">
      <div class="container">
        <div class="home-tabs">
          <el-tabs v-model="activeTab" @tab-change="handleTabChange">
            <el-tab-pane label="推荐" name="recommend" />
            <el-tab-pane label="热门" name="hot" />
            <el-tab-pane label="关注" name="following" v-if="isLoggedIn" />
          </el-tabs>
        </div>
        
        <div v-if="loading" class="loading-more">
          <el-icon class="is-loading"><Loading /></el-icon>
          加载中...
        </div>
        
        <div v-else-if="posts.length === 0" class="empty-state">
          <el-icon size="64" color="#ddd"><DocumentRemove /></el-icon>
          <p class="empty-text">暂无内容</p>
        </div>
        
        <div v-else class="masonry-container">
          <div
            v-for="post in posts"
            :key="post.id"
            class="masonry-item"
            @click="goToPostDetail(post.id)"
          >
            <div class="post-card">
              <div class="post-images" v-if="post.imageList && post.imageList.length > 0">
                <img
                  v-if="post.imageList.length === 1"
                  :src="post.imageList[0]"
                  class="single-image"
                  :style="{ maxHeight: post.imageList.length === 1 ? '400px' : 'auto' }"
                />
                <div
                  v-else
                  class="multi-images"
                  :class="post.imageList.length >= 3 ? 'three-col' : 'two-col'"
                >
                  <img
                    v-for="(img, index) in post.imageList.slice(0, 9)"
                    :key="index"
                    :src="img"
                  />
                </div>
              </div>
              
              <div class="post-content">
                <h3 class="post-title text-ellipsis-2" v-if="post.title">{{ post.title }}</h3>
                <p class="post-text text-ellipsis-2">{{ post.content }}</p>
                
                <div class="post-tags" v-if="post.topics && post.topics.length > 0">
                  <span
                    v-for="topic in post.topics"
                    :key="topic.id"
                    class="tag"
                    @click.stop="goToTopic(topic.id)"
                  >
                    #{{ topic.name }}
                  </span>
                </div>
                
                <div class="post-footer">
                  <div class="author-info" @click.stop="goToUser(post.author?.id)">
                    <el-avatar :size="28" :src="post.author?.avatar" class="avatar-small">
                      <el-icon><User /></el-icon>
                    </el-avatar>
                    <span class="author-name">{{ post.author?.nickname || post.author?.username }}</span>
                  </div>
                  
                  <div class="post-actions">
                    <div
                      class="action-btn"
                      :class="{ active: post.isLiked }"
                      @click.stop="toggleLike(post)"
                    >
                      <el-icon v-if="post.isLiked"><HeartFilled /></el-icon>
                      <el-icon v-else><Heart /></el-icon>
                      <span>{{ post.likeCount || 0 }}</span>
                    </div>
                    <div class="action-btn">
                      <el-icon><ChatDotRound /></el-icon>
                      <span>{{ post.commentCount || 0 }}</span>
                    </div>
                    <div
                      class="action-btn"
                      :class="{ active: post.isFavorited }"
                      @click.stop="toggleFavorite(post)"
                    >
                      <el-icon v-if="post.isFavorited"><StarFilled /></el-icon>
                      <el-icon v-else><Star /></el-icon>
                      <span>{{ post.favoriteCount || 0 }}</span>
                    </div>
                  </div>
                </div>
              </div>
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
import { ref, computed, onMounted, onActivated } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { postApi } from '@/api'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('recommend')
const posts = ref([])
const loading = ref(false)
const hasMore = ref(true)
const page = ref(1)
const size = ref(20)

const isLoggedIn = computed(() => userStore.isLoggedIn)

const fetchPosts = async (reset = false) => {
  if (reset) {
    page.value = 1
    posts.value = []
    hasMore.value = true
  }
  
  if (loading.value || !hasMore.value) return
  
  loading.value = true
  
  try {
    let res
    switch (activeTab.value) {
      case 'hot':
        res = await postApi.getHot(page.value, size.value)
        break
      case 'following':
        res = await postApi.getFollowing(page.value, size.value)
        break
      default:
        res = await postApi.getRecommend(page.value, size.value)
    }
    
    const newPosts = res.data?.records || []
    posts.value = [...posts.value, ...newPosts]
    hasMore.value = newPosts.length === size.value
    if (hasMore.value) page.value++
  } catch (error) {
    console.error('获取内容失败:', error)
    ElMessage.error('获取内容失败')
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  fetchPosts(true)
}

const loadMore = () => {
  fetchPosts()
}

const goToPostDetail = (postId) => {
  router.push(`/post/${postId}`)
}

const goToUser = (userId) => {
  if (userId) {
    router.push(`/user/${userId}`)
  }
}

const goToTopic = (topicId) => {
  if (topicId) {
    router.push(`/topics?id=${topicId}`)
  }
}

const toggleLike = async (post) => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  try {
    if (post.isLiked) {
      await postApi.unlike(post.id)
      post.isLiked = false
      post.likeCount = Math.max((post.likeCount || 0) - 1, 0)
    } else {
      await postApi.like(post.id)
      post.isLiked = true
      post.likeCount = (post.likeCount || 0) + 1
    }
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

const toggleFavorite = async (post) => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  try {
    if (post.isFavorited) {
      await postApi.unfavorite(post.id)
      post.isFavorited = false
      post.favoriteCount = Math.max((post.favoriteCount || 0) - 1, 0)
    } else {
      await postApi.favorite(post.id)
      post.isFavorited = true
      post.favoriteCount = (post.favoriteCount || 0) + 1
    }
  } catch (error) {
    console.error('收藏失败:', error)
  }
}

onMounted(() => {
  fetchPosts()
})

onActivated(() => {
  fetchPosts()
})
</script>

<style scoped lang="scss">
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px;
}

.home-tabs {
  background: #fff;
  border-radius: 12px;
  margin: 16px 0;
  padding: 0 16px;
  
  :deep(.el-tabs__header) {
    margin: 0;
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

.loading-more {
  text-align: center;
  padding: 30px;
  color: #999;
  
  .is-loading {
    margin-right: 8px;
  }
}
</style>
