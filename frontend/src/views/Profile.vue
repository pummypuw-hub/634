<template>
  <div class="app-container">
    <AppHeader />
    
    <div class="main-content">
      <div class="container">
        <div v-if="!userInfo" class="empty-state">
          <el-icon size="64" color="#ddd"><User /></el-icon>
          <p class="empty-text">请先登录</p>
          <el-button type="primary" @click="router.push('/login')">去登录</el-button>
        </div>
        
        <div v-else class="user-profile">
          <div class="profile-header card">
            <div class="profile-info">
              <div class="avatar-wrapper">
                <el-avatar :size="80" :src="userInfo.avatar" class="avatar-large avatar-placeholder">
                  <el-icon size="40"><User /></el-icon>
                </el-avatar>
              </div>
              
              <div class="user-info">
                <h2 class="nickname">{{ userInfo.nickname || userInfo.username }}</h2>
                <p class="bio">{{ userInfo.bio || '这个人很懒，什么都没写~' }}</p>
                <div class="meta-info" v-if="userInfo.location || userInfo.birthday">
                  <span v-if="userInfo.location">
                    <el-icon><Location /></el-icon>
                    {{ userInfo.location }}
                  </span>
                  <span v-if="userInfo.birthday">
                    <el-icon><Calendar /></el-icon>
                    {{ formatDate(userInfo.birthday) }}
                  </span>
                </div>
              </div>
              
              <el-button type="primary" @click="showEdit = true">
                <el-icon><Edit /></el-icon>
                编辑资料
              </el-button>
            </div>
            
            <div class="profile-stats">
              <div class="stat-item" @click="activeTab = 'posts'">
                <div class="stat-value">{{ postCount }}</div>
                <div class="stat-label">作品</div>
              </div>
              <div class="stat-item" @click="activeTab = 'favorites'">
                <div class="stat-value">{{ favoriteCount }}</div>
                <div class="stat-label">收藏</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ followingCount }}</div>
                <div class="stat-label">关注</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ followerCount }}</div>
                <div class="stat-label">粉丝</div>
              </div>
            </div>
          </div>
          
          <div class="profile-tabs card">
            <el-tabs v-model="activeTab" @tab-change="handleTabChange">
              <el-tab-pane label="我的作品" name="posts" />
              <el-tab-pane label="我的收藏" name="favorites" />
            </el-tabs>
          </div>
          
          <div v-if="loading" class="loading-more">
            <el-icon class="is-loading"><Loading /></el-icon>
            加载中...
          </div>
          
          <div v-else-if="posts.length === 0" class="empty-state">
            <el-icon size="64" color="#ddd"><DocumentRemove /></el-icon>
            <p class="empty-text">
              {{ activeTab === 'posts' ? '还没有发布过内容' : '还没有收藏任何内容' }}
            </p>
            <el-button v-if="activeTab === 'posts'" type="primary" @click="router.push('/publish')">
              去发布
            </el-button>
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
          
          <div v-if="hasMore && !loading" class="loading-more">
            <el-button type="text" @click="loadMore">加载更多</el-button>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog v-model="showEdit" title="编辑资料" width="500px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="头像">
          <el-avatar :size="80" :src="editForm.avatar" class="avatar-placeholder">
            <el-icon size="40"><User /></el-icon>
          </el-avatar>
        </el-form-item>
        <el-form-item label="简介">
          <el-input
            v-model="editForm.bio"
            type="textarea"
            :rows="3"
            placeholder="介绍一下自己吧"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="editForm.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
            <el-radio :value="0">保密</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="所在地">
          <el-input v-model="editForm.location" placeholder="请输入所在地" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEdit = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { userApi, postApi, followApi } from '@/api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import AppHeader from '@/components/AppHeader.vue'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('posts')
const posts = ref([])
const loading = ref(false)
const hasMore = ref(true)
const page = ref(1)
const size = ref(20)
const showEdit = ref(false)
const saving = ref(false)
const postCount = ref(0)
const favoriteCount = ref(0)
const followingCount = ref(0)
const followerCount = ref(0)

const userInfo = computed(() => userStore.userInfo)

const editForm = reactive({
  nickname: '',
  avatar: '',
  bio: '',
  gender: 0,
  location: ''
})

watch(showEdit, (val) => {
  if (val && userInfo.value) {
    editForm.nickname = userInfo.value.nickname || ''
    editForm.avatar = userInfo.value.avatar || ''
    editForm.bio = userInfo.value.bio || ''
    editForm.gender = userInfo.value.gender || 0
    editForm.location = userInfo.value.location || ''
  }
})

const fetchUserStats = async () => {
  if (!userInfo.value?.id) return
  
  try {
    const res = await userApi.getUserById(userInfo.value.id)
    postCount.value = res.data?.postCount || 0
    followingCount.value = res.data?.followingCount || 0
    followerCount.value = res.data?.followerCount || 0
  } catch (error) {
    console.error('获取用户统计失败:', error)
  }
}

const fetchPosts = async (reset = false) => {
  if (!userInfo.value?.id) return
  if (reset) {
    page.value = 1
    posts.value = []
    hasMore.value = true
  }
  
  if (loading.value || !hasMore.value) return
  
  loading.value = true
  
  try {
    let res
    if (activeTab.value === 'posts') {
      res = await postApi.getByUser(userInfo.value.id, page.value, size.value)
    } else {
      res = await postApi.getFavorites(page.value, size.value)
    }
    
    const newPosts = res.data?.records || []
    posts.value = [...posts.value, ...newPosts]
    hasMore.value = newPosts.length === size.value
    if (hasMore.value) page.value++
    
    if (activeTab.value === 'favorites') {
      favoriteCount.value = posts.value.length
    }
  } catch (error) {
    console.error('获取内容失败:', error)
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

const formatDate = (date) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD')
}

const goToPostDetail = (postId) => {
  router.push(`/post/${postId}`)
}

const saveProfile = async () => {
  saving.value = true
  
  try {
    const data = {}
    if (editForm.nickname) data.nickname = editForm.nickname
    if (editForm.avatar) data.avatar = editForm.avatar
    if (editForm.bio !== undefined) data.bio = editForm.bio
    if (editForm.gender !== undefined) data.gender = editForm.gender
    if (editForm.location !== undefined) data.location = editForm.location
    
    await userStore.updateUser(data)
    ElMessage.success('保存成功')
    showEdit.value = false
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  if (userInfo.value) {
    fetchUserStats()
    fetchPosts()
  }
})
</script>

<style scoped lang="scss">
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px;
}

.user-profile {
  margin-top: 16px;
}

.profile-header {
  padding: 24px;
  margin-bottom: 16px;
  
  .profile-info {
    display: flex;
    align-items: flex-start;
    gap: 20px;
    margin-bottom: 20px;
    
    .user-info {
      flex: 1;
      
      .nickname {
        font-size: 22px;
        font-weight: 600;
        margin-bottom: 8px;
      }
      
      .bio {
        font-size: 14px;
        color: #666;
        line-height: 1.5;
        margin-bottom: 12px;
      }
      
      .meta-info {
        display: flex;
        gap: 20px;
        font-size: 13px;
        color: #999;
        
        span {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }
    }
  }
  
  .profile-stats {
    display: flex;
    justify-content: space-around;
    padding-top: 20px;
    border-top: 1px solid #f0f0f0;
    
    .stat-item {
      text-align: center;
      cursor: pointer;
      transition: transform 0.2s;
      
      &:hover {
        transform: translateY(-2px);
      }
      
      .stat-value {
        font-size: 24px;
        font-weight: 600;
        color: #333;
      }
      
      .stat-label {
        font-size: 13px;
        color: #999;
        margin-top: 4px;
      }
    }
  }
}

.profile-tabs {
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
}

.loading-more {
  text-align: center;
  padding: 30px;
  color: #999;
}
</style>
