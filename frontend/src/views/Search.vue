<template>
  <div class="app-container">
    <AppHeader />
    
    <div class="main-content">
      <div class="container">
        <div class="search-header card">
          <div class="search-header-left">
            <el-button 
              type="text" 
              @click="goBack" 
              class="back-btn"
            >
              <el-icon size="20"><ArrowLeft /></el-icon>
            </el-button>
          </div>
          
          <el-input
            v-model="searchKeyword"
            placeholder="搜索内容、用户、话题"
            :prefix-icon="Search"
            size="large"
            clearable
            @keyup.enter="doSearch"
            @clear="clearSearch"
          >
            <template #append>
              <el-button type="primary" @click="doSearch" :loading="searching">
                搜索
              </el-button>
            </template>
          </el-input>
        </div>
        
        <div v-if="!hasSearched" class="search-tips card">
          <h3 class="section-title">热门搜索</h3>
          <div class="hot-tags">
            <el-tag
              v-for="tag in hotTags"
              :key="tag"
              class="tag"
              @click="searchByTag(tag)"
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>
        
        <div v-else-if="searching" class="loading-more">
          <el-icon class="is-loading"><Loading /></el-icon>
          搜索中...
        </div>
        
        <div v-else>
          <div class="search-tabs card">
            <el-tabs v-model="activeTab" @tab-change="handleTabChange">
              <el-tab-pane label="内容" name="posts">
                <span class="count" v-if="postsTotal > 0">({{ postsTotal }})</span>
              </el-tab-pane>
              <el-tab-pane label="用户" name="users">
                <span class="count" v-if="usersTotal > 0">({{ usersTotal }})</span>
              </el-tab-pane>
              <el-tab-pane label="话题" name="topics">
                <span class="count" v-if="topicsTotal > 0">({{ topicsTotal }})</span>
              </el-tab-pane>
            </el-tabs>
          </div>
          
          <div v-if="activeTab === 'posts'">
            <div v-if="posts.length === 0" class="empty-state">
              <el-icon size="64" color="#ddd"><DocumentRemove /></el-icon>
              <p class="empty-text">没有找到相关内容</p>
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
                    
                    <div class="post-footer">
                      <div class="post-actions">
                        <div class="action-btn">
                          <el-icon><Heart /></el-icon>
                          <span>{{ post.likeCount || 0 }}</span>
                        </div>
                        <div class="action-btn">
                          <el-icon><ChatDotRound /></el-icon>
                          <span>{{ post.commentCount || 0 }}</span>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <div v-if="activeTab === 'users'">
            <div v-if="users.length === 0" class="empty-state">
              <el-icon size="64" color="#ddd"><UserRemove /></el-icon>
              <p class="empty-text">没有找到相关用户</p>
            </div>
            
            <div v-else class="user-list card">
              <div
                v-for="user in users"
                :key="user.id"
                class="user-item"
                @click="goToUser(user.id)"
              >
                <el-avatar :size="48" :src="user.avatar" class="avatar-medium">
                  <el-icon size="24"><User /></el-icon>
                </el-avatar>
                <div class="user-info">
                  <div class="user-name">{{ user.nickname || user.username }}</div>
                  <div class="user-bio text-ellipsis">{{ user.bio || '暂无简介' }}</div>
                  <div class="user-stats">
                    <span>{{ user.postCount || 0 }} 作品</span>
                    <span>{{ user.followerCount || 0 }} 粉丝</span>
                  </div>
                </div>
                <el-button
                  v-if="isLoggedIn && user.id !== currentUserId"
                  :type="user.isFollowed ? '' : 'primary'"
                  size="small"
                  @click.stop="toggleUserFollow(user)"
                >
                  {{ user.isFollowed ? '已关注' : '关注' }}
                </el-button>
              </div>
            </div>
          </div>
          
          <div v-if="activeTab === 'topics'">
            <div v-if="topics.length === 0" class="empty-state">
              <el-icon size="64" color="#ddd"><Collection /></el-icon>
              <p class="empty-text">没有找到相关话题</p>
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
                    @click.stop="toggleTopicFollow(topic)"
                  >
                    {{ topic.isFollowed ? '已关注' : '关注' }}
                  </el-button>
                </div>
              </div>
            </div>
          </div>
          
          <div v-if="hasMore && !searching" class="loading-more">
            <el-button type="text" @click="loadMore">加载更多</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { postApi, userApi, topicApi, followApi } from '@/api'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Search, Loading, DocumentRemove, UserRemove, Collection, Heart, ChatDotRound, User } from '@element-plus/icons-vue'
import AppHeader from '@/components/AppHeader.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeTab = ref('posts')
const searchKeyword = ref('')
const searching = ref(false)
const hasSearched = ref(false)
const hasMore = ref(true)
const page = ref(1)
const size = ref(20)

const posts = ref([])
const users = ref([])
const topics = ref([])
const postsTotal = ref(0)
const usersTotal = ref(0)
const topicsTotal = ref(0)

const hotTags = ref(['美食', '旅行', '摄影', '健身', '音乐', '读书', '时尚', '科技'])

const isLoggedIn = computed(() => userStore.isLoggedIn)
const userInfo = computed(() => userStore.userInfo)
const currentUserId = computed(() => userInfo.value?.id)

const searchPosts = async (reset = false) => {
  if (reset) {
    page.value = 1
    posts.value = []
    hasMore.value = true
  }
  
  if (searching.value || !hasMore.value) return
  
  searching.value = true
  
  try {
    const res = await postApi.search(searchKeyword.value.trim(), page.value, size.value)
    const newPosts = res.data?.records || []
    posts.value = [...posts.value, ...newPosts]
    postsTotal.value = res.data?.total || 0
    hasMore.value = newPosts.length === size.value
    if (hasMore.value) page.value++
  } catch (error) {
    console.error('搜索内容失败:', error)
  } finally {
    searching.value = false
  }
}

const searchUsers = async (reset = false) => {
  if (reset) {
    page.value = 1
    users.value = []
    hasMore.value = true
  }
  
  if (searching.value || !hasMore.value) return
  
  searching.value = true
  
  try {
    const res = await userApi.searchUsers(searchKeyword.value.trim(), page.value, size.value)
    const newUsers = res.data?.records || []
    users.value = [...users.value, ...newUsers]
    usersTotal.value = res.data?.total || 0
    hasMore.value = newUsers.length === size.value
    if (hasMore.value) page.value++
  } catch (error) {
    console.error('搜索用户失败:', error)
  } finally {
    searching.value = false
  }
}

const searchTopics = async (reset = false) => {
  if (reset) {
    page.value = 1
    topics.value = []
    hasMore.value = true
  }
  
  if (searching.value || !hasMore.value) return
  
  searching.value = true
  
  try {
    const res = await topicApi.search(searchKeyword.value.trim(), page.value, size.value)
    const newTopics = res.data?.records || []
    topics.value = [...topics.value, ...newTopics]
    topicsTotal.value = res.data?.total || 0
    hasMore.value = newTopics.length === size.value
    if (hasMore.value) page.value++
  } catch (error) {
    console.error('搜索话题失败:', error)
  } finally {
    searching.value = false
  }
}

const doSearch = () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  
  hasSearched.value = true
  page.value = 1
  hasMore.value = true
  
  searchCurrentTab(true)
}

const searchCurrentTab = (reset = false) => {
  switch (activeTab.value) {
    case 'posts':
      searchPosts(reset)
      break
    case 'users':
      searchUsers(reset)
      break
    case 'topics':
      searchTopics(reset)
      break
  }
}

const handleTabChange = () => {
  if (hasSearched.value) {
    searchCurrentTab(true)
  }
}

const loadMore = () => {
  searchCurrentTab()
}

const clearSearch = () => {
  hasSearched.value = false
  posts.value = []
  users.value = []
  topics.value = []
  postsTotal.value = 0
  usersTotal.value = 0
  topicsTotal.value = 0
}

const searchByTag = (tag) => {
  searchKeyword.value = tag
  doSearch()
}

const toggleUserFollow = async (user) => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  try {
    if (user.isFollowed) {
      await followApi.unfollow(user.id)
      user.isFollowed = false
    } else {
      await followApi.follow(user.id)
      user.isFollowed = true
    }
    ElMessage.success(user.isFollowed ? '关注成功' : '已取消关注')
  } catch (error) {
    console.error('关注失败:', error)
  }
}

const toggleTopicFollow = async (topic) => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  try {
    if (topic.isFollowed) {
      await topicApi.unfollow(topic.id)
      topic.isFollowed = false
    } else {
      await topicApi.follow(topic.id)
      topic.isFollowed = true
    }
    ElMessage.success(topic.isFollowed ? '关注成功' : '已取消关注')
  } catch (error) {
    console.error('关注话题失败:', error)
  }
}

const goToPostDetail = (postId) => {
  router.push(`/post/${postId}`)
}

const goToUser = (userId) => {
  router.push(`/user/${userId}`)
}

const goToTopicDetail = (topicId) => {
  router.push(`/home?topicId=${topicId}`)
}

const goBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/home')
  }
}

onMounted(() => {
  const keyword = route.query.keyword
  if (keyword) {
    searchKeyword.value = keyword
    doSearch()
  }
})
</script>

<style scoped lang="scss">
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px;
}

.search-header {
  padding: 16px;
  margin: 16px 0;
  display: flex;
  align-items: center;
  gap: 12px;
  
  .search-header-left {
    flex-shrink: 0;
  }
  
  .back-btn {
    width: 40px;
    height: 40px;
    padding: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    transition: background-color 0.2s;
    
    &:hover {
      background-color: #f5f5f5;
    }
  }
  
  :deep(.el-input) {
    flex: 1;
  }
}

.search-tips {
  padding: 20px;
  
  .section-title {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 16px;
  }
  
  .hot-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    
    .tag {
      cursor: pointer;
      transition: all 0.2s;
      
      &:hover {
        background: #ff2442;
        border-color: #ff2442;
        color: #fff;
      }
    }
  }
}

.search-tabs {
  margin-bottom: 16px;
  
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
  
  .count {
    color: #999;
    font-size: 12px;
    margin-left: 4px;
  }
}

.user-list {
  padding: 0 16px;
  
  .user-item {
    display: flex;
    align-items: center;
    padding: 16px 0;
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
    
    &:hover {
      background: #fafafa;
    }
    
    &:last-child {
      border-bottom: none;
    }
    
    .user-info {
      flex: 1;
      margin-left: 16px;
      
      .user-name {
        font-size: 16px;
        font-weight: 500;
        color: #333;
      }
      
      .user-bio {
        font-size: 13px;
        color: #666;
        margin: 6px 0;
      }
      
      .user-stats {
        font-size: 12px;
        color: #999;
        
        span {
          margin-right: 16px;
        }
      }
    }
  }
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
