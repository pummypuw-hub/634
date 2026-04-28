<template>
  <div class="app-container">
    <AppHeader />
    
    <div class="main-content">
      <div class="container">
        <div v-if="loading" class="loading-more">
          <el-icon class="is-loading"><Loading /></el-icon>
          加载中...
        </div>
        
        <div v-else-if="!user" class="empty-state">
          <el-icon size="64" color="#ddd"><UserRemove /></el-icon>
          <p class="empty-text">用户不存在</p>
        </div>
        
        <div v-else class="user-profile">
          <div class="profile-header card">
            <div class="profile-info">
              <div class="avatar-wrapper">
                <el-avatar :size="80" :src="user.avatar" class="avatar-large avatar-placeholder">
                  <el-icon size="40"><User /></el-icon>
                </el-avatar>
              </div>
              
              <div class="user-info">
                <h2 class="nickname">{{ user.nickname || user.username }}</h2>
                <p class="bio">{{ user.bio || '这个人很懒，什么都没写~' }}</p>
                <div class="meta-info" v-if="user.location">
                  <span>
                    <el-icon><Location /></el-icon>
                    {{ user.location }}
                  </span>
                </div>
              </div>
              
              <div v-if="isLoggedIn && userId !== currentUserId" class="action-buttons">
                <el-button
                  :type="user.isFollowed ? '' : 'primary'"
                  @click="toggleFollow"
                >
                  {{ user.isFollowed ? '已关注' : '关注' }}
                </el-button>
                <el-button @click="goToMessage">
                  <el-icon><ChatDotRound /></el-icon>
                  私信
                </el-button>
              </div>
            </div>
            
            <div class="profile-stats">
              <div class="stat-item">
                <div class="stat-value">{{ user.postCount || 0 }}</div>
                <div class="stat-label">作品</div>
              </div>
              <div class="stat-item" @click="showFollowers = true">
                <div class="stat-value">{{ user.followerCount || 0 }}</div>
                <div class="stat-label">粉丝</div>
              </div>
              <div class="stat-item" @click="showFollowing = true">
                <div class="stat-value">{{ user.followingCount || 0 }}</div>
                <div class="stat-label">关注</div>
              </div>
            </div>
          </div>
          
          <div class="section-title">TA的作品</div>
          
          <div v-if="postsLoading" class="loading-more">
            <el-icon class="is-loading"><Loading /></el-icon>
            加载中...
          </div>
          
          <div v-else-if="posts.length === 0" class="empty-state">
            <el-icon size="64" color="#ddd"><DocumentRemove /></el-icon>
            <p class="empty-text">暂无作品</p>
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
          
          <div v-if="hasMore && !postsLoading" class="loading-more">
            <el-button type="text" @click="loadMore">加载更多</el-button>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog v-model="showFollowers" title="粉丝列表" width="500px">
      <div v-if="followersLoading" class="loading-more">加载中...</div>
      <div v-else-if="followers.length === 0" class="empty-state">
        <el-icon size="48" color="#ddd"><UserRemove /></el-icon>
        <p>暂无粉丝</p>
      </div>
      <div v-else class="user-list">
        <div
          v-for="u in followers"
          :key="u.id"
          class="user-item"
          @click="goToUser(u.id)"
        >
          <el-avatar :size="40" :src="u.avatar" class="avatar-small">
            <el-icon><User /></el-icon>
          </el-avatar>
          <div class="user-info">
            <div class="user-name">{{ u.nickname || u.username }}</div>
            <div class="user-bio text-ellipsis">{{ u.bio || '暂无简介' }}</div>
          </div>
          <el-button
            v-if="isLoggedIn && u.id !== currentUserId"
            :type="u.isFollowed ? '' : 'primary'"
            size="small"
            @click.stop="toggleUserFollow(u)"
          >
            {{ u.isFollowed ? '已关注' : '关注' }}
          </el-button>
        </div>
      </div>
    </el-dialog>
    
    <el-dialog v-model="showFollowing" title="关注列表" width="500px">
      <div v-if="followingLoading" class="loading-more">加载中...</div>
      <div v-else-if="following.length === 0" class="empty-state">
        <el-icon size="48" color="#ddd"><UserRemove /></el-icon>
        <p>暂无关注</p>
      </div>
      <div v-else class="user-list">
        <div
          v-for="u in following"
          :key="u.id"
          class="user-item"
          @click="goToUser(u.id)"
        >
          <el-avatar :size="40" :src="u.avatar" class="avatar-small">
            <el-icon><User /></el-icon>
          </el-avatar>
          <div class="user-info">
            <div class="user-name">{{ u.nickname || u.username }}</div>
            <div class="user-bio text-ellipsis">{{ u.bio || '暂无简介' }}</div>
          </div>
          <el-button
            v-if="isLoggedIn && u.id !== currentUserId"
            :type="u.isFollowed ? '' : 'primary'"
            size="small"
            @click.stop="toggleUserFollow(u)"
          >
            {{ u.isFollowed ? '已关注' : '关注' }}
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { userApi, postApi, followApi, messageApi } from '@/api'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const userId = computed(() => route.params.id)
const isLoggedIn = computed(() => userStore.isLoggedIn)
const userInfo = computed(() => userStore.userInfo)
const currentUserId = computed(() => userInfo.value?.id)

const user = ref(null)
const loading = ref(false)
const posts = ref([])
const postsLoading = ref(false)
const hasMore = ref(true)
const page = ref(1)
const size = ref(20)
const showFollowers = ref(false)
const showFollowing = ref(false)
const followers = ref([])
const following = ref([])
const followersLoading = ref(false)
const followingLoading = ref(false)

const fetchUser = async () => {
  loading.value = true
  
  try {
    const res = await userApi.getUserById(userId.value)
    user.value = res.data
  } catch (error) {
    console.error('获取用户信息失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchPosts = async (reset = false) => {
  if (reset) {
    page.value = 1
    posts.value = []
    hasMore.value = true
  }
  
  if (postsLoading.value || !hasMore.value) return
  
  postsLoading.value = true
  
  try {
    const res = await postApi.getByUser(userId.value, page.value, size.value)
    const newPosts = res.data?.records || []
    posts.value = [...posts.value, ...newPosts]
    hasMore.value = newPosts.length === size.value
    if (hasMore.value) page.value++
  } catch (error) {
    console.error('获取用户作品失败:', error)
  } finally {
    postsLoading.value = false
  }
}

const loadMore = () => {
  fetchPosts()
}

const toggleFollow = async () => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  try {
    if (user.value.isFollowed) {
      await followApi.unfollow(userId.value)
      user.value.isFollowed = false
      if (user.value.followerCount > 0) user.value.followerCount--
    } else {
      await followApi.follow(userId.value)
      user.value.isFollowed = true
      user.value.followerCount = (user.value.followerCount || 0) + 1
    }
    ElMessage.success(user.value.isFollowed ? '关注成功' : '已取消关注')
  } catch (error) {
    console.error('关注失败:', error)
  }
}

const toggleUserFollow = async (u) => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  try {
    if (u.isFollowed) {
      await followApi.unfollow(u.id)
      u.isFollowed = false
    } else {
      await followApi.follow(u.id)
      u.isFollowed = true
    }
    ElMessage.success(u.isFollowed ? '关注成功' : '已取消关注')
  } catch (error) {
    console.error('关注失败:', error)
  }
}

const goToPostDetail = (postId) => {
  router.push(`/post/${postId}`)
}

const goToUser = (uId) => {
  if (uId === userId.value) return
  showFollowers.value = false
  showFollowing.value = false
  router.push(`/user/${uId}`)
}

const goToMessage = () => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  router.push('/messages')
}

const fetchFollowers = async () => {
  followersLoading.value = true
  
  try {
    const res = await followApi.getFollowers(userId.value)
    followers.value = res.data || []
  } catch (error) {
    console.error('获取粉丝列表失败:', error)
  } finally {
    followersLoading.value = false
  }
}

const fetchFollowing = async () => {
  followingLoading.value = true
  
  try {
    const res = await followApi.getFollowing(userId.value)
    following.value = res.data || []
  } catch (error) {
    console.error('获取关注列表失败:', error)
  } finally {
    followingLoading.value = false
  }
}

watch(showFollowers, (val) => {
  if (val) fetchFollowers()
})

watch(showFollowing, (val) => {
  if (val) fetchFollowing()
})

watch(userId, () => {
  fetchUser()
  fetchPosts(true)
})

onMounted(() => {
  fetchUser()
  fetchPosts()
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
        font-size: 13px;
        color: #999;
        
        span {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }
    }
    
    .action-buttons {
      display: flex;
      gap: 12px;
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

.section-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 16px;
  padding-left: 8px;
  border-left: 3px solid #ff2442;
}

.loading-more {
  text-align: center;
  padding: 30px;
  color: #999;
}

.user-list {
  max-height: 400px;
  overflow-y: auto;
  
  .user-item {
    display: flex;
    align-items: center;
    padding: 12px 0;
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
      margin-left: 12px;
      
      .user-name {
        font-size: 15px;
        font-weight: 500;
        color: #333;
      }
      
      .user-bio {
        font-size: 13px;
        color: #999;
        margin-top: 4px;
      }
    }
  }
}
</style>
