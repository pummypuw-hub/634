<template>
  <div class="app-container">
    <AppHeader />
    
    <div class="main-content">
      <div class="container">
        <div v-if="loading" class="loading-more">
          <el-icon class="is-loading"><Loading /></el-icon>
          加载中...
        </div>
        
        <div v-else-if="!post" class="empty-state">
          <el-icon size="64" color="#ddd"><DocumentRemove /></el-icon>
          <p class="empty-text">内容不存在或已被删除</p>
        </div>
        
        <div v-else class="detail-content">
          <div class="post-detail card">
            <div class="post-header">
              <div class="author-info" @click="goToUser(post.author?.id)">
                <el-avatar :size="48" :src="post.author?.avatar" class="avatar-medium">
                  <el-icon size="24"><User /></el-icon>
                </el-avatar>
                <div class="author-detail">
                  <div class="author-name">{{ post.author?.nickname || post.author?.username }}</div>
                  <div class="post-time">{{ formatTime(post.createdAt) }}</div>
                </div>
              </div>
              
              <div class="header-actions">
                <el-button
                  v-if="isLoggedIn && post.author?.id !== currentUserId"
                  :type="post.author?.isFollowed ? '' : 'primary'"
                  size="small"
                  @click="toggleFollow"
                >
                  {{ post.author?.isFollowed ? '已关注' : '关注' }}
                </el-button>
              </div>
            </div>
            
            <h1 class="post-title" v-if="post.title">{{ post.title }}</h1>
            
            <div class="post-text">{{ post.content }}</div>
            
            <div class="post-images" v-if="post.imageList && post.imageList.length > 0">
              <el-image
                v-for="(img, index) in post.imageList"
                :key="index"
                :src="img"
                :preview-src-list="post.imageList"
                :initial-index="index"
                fit="cover"
                class="post-image"
              />
            </div>
            
            <div class="post-tags" v-if="post.topics && post.topics.length > 0">
              <el-tag
                v-for="topic in post.topics"
                :key="topic.id"
                type="danger"
                effect="plain"
                class="tag"
                @click="goToTopic(topic.id)"
              >
                #{{ topic.name }}
              </el-tag>
            </div>
            
            <div class="post-stats">
              <div class="stat-item">
                <el-icon><View /></el-icon>
                <span>{{ post.viewCount || 0 }} 浏览</span>
              </div>
              <div class="stat-item">
                <el-icon><Heart /></el-icon>
                <span>{{ post.likeCount || 0 }} 点赞</span>
              </div>
              <div class="stat-item">
                <el-icon><ChatDotRound /></el-icon>
                <span>{{ post.commentCount || 0 }} 评论</span>
              </div>
              <div class="stat-item">
                <el-icon><Star /></el-icon>
                <span>{{ post.favoriteCount || 0 }} 收藏</span>
              </div>
            </div>
            
            <div class="post-actions">
              <el-button
                :type="post.isLiked ? 'danger' : 'default'"
                @click="toggleLike"
              >
                <el-icon><Heart v-if="!post.isLiked" /><HeartFilled v-else /></el-icon>
                点赞
              </el-button>
              <el-button
                :type="post.isFavorited ? 'warning' : 'default'"
                @click="toggleFavorite"
              >
                <el-icon><Star v-if="!post.isFavorited" /><StarFilled v-else /></el-icon>
                收藏
              </el-button>
              <el-button @click="scrollToComments">
                <el-icon><ChatDotRound /></el-icon>
                评论
              </el-button>
            </div>
          </div>
          
          <div class="comments-section card" ref="commentsRef">
            <h3 class="section-title">评论 ({{ post.commentCount || 0 }})</h3>
            
            <div class="comment-input-section" v-if="isLoggedIn">
              <el-avatar :size="32" :src="userInfo?.avatar" class="avatar-small">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="input-wrapper">
                <el-input
                  v-model="commentContent"
                  type="textarea"
                  :rows="2"
                  placeholder="写下你的评论..."
                  maxlength="500"
                  show-word-limit
                />
                <el-button type="primary" @click="submitComment">发送</el-button>
              </div>
            </div>
            
            <div v-else class="login-tip">
              登录后才能发表评论哦~
              <router-link to="/login">立即登录</router-link>
            </div>
            
            <div v-if="commentsLoading" class="loading-more">
              <el-icon class="is-loading"><Loading /></el-icon>
              加载评论中...
            </div>
            
            <div v-else-if="comments.length === 0" class="empty-state">
              <el-icon size="48" color="#ddd"><ChatDotRound /></el-icon>
              <p class="empty-text">暂无评论，快来抢沙发吧~</p>
            </div>
            
            <div v-else class="comments-list">
              <div
                v-for="comment in comments"
                :key="comment.id"
                class="comment-item"
              >
                <div class="comment-header">
                  <div class="user-info" @click="goToUser(comment.user?.id)">
                    <el-avatar :size="36" :src="comment.user?.avatar" class="avatar-small">
                      <el-icon><User /></el-icon>
                    </el-avatar>
                    <div>
                      <div class="user-name">
                        {{ comment.user?.nickname || comment.user?.username }}
                        <span class="reply-to" v-if="comment.replyToUser">
                          回复 <span>{{ comment.replyToUser?.nickname || comment.replyToUser?.username }}</span>
                        </span>
                      </div>
                    </div>
                  </div>
                  <div class="comment-time">{{ formatTime(comment.createdAt) }}</div>
                </div>
                
                <div class="comment-content">{{ comment.content }}</div>
                
                <div class="comment-actions">
                  <div
                    class="action"
                    :class="{ liked: comment.isLiked }"
                    @click="toggleCommentLike(comment)"
                  >
                    <el-icon><Heart v-if="!comment.isLiked" /><HeartFilled v-else /></el-icon>
                    <span>{{ comment.likeCount || 0 }}</span>
                  </div>
                  <div class="action" @click="startReply(comment)">
                    <el-icon><Edit /></el-icon>
                    <span>回复</span>
                  </div>
                </div>
                
                <div v-if="comment.children && comment.children.length > 0" class="reply-list">
                  <div
                    v-for="reply in comment.children"
                    :key="reply.id"
                    class="comment-item"
                  >
                    <div class="comment-header">
                      <div class="user-info" @click="goToUser(reply.user?.id)">
                        <el-avatar :size="28" :src="reply.user?.avatar" class="avatar-small">
                          <el-icon><User /></el-icon>
                        </el-avatar>
                        <div>
                          <div class="user-name">
                            {{ reply.user?.nickname || reply.user?.username }}
                            <span class="reply-to" v-if="reply.replyToUser">
                              回复 <span>{{ reply.replyToUser?.nickname || reply.replyToUser?.username }}</span>
                            </span>
                          </div>
                        </div>
                      </div>
                      <div class="comment-time">{{ formatTime(reply.createdAt) }}</div>
                    </div>
                    <div class="comment-content">{{ reply.content }}</div>
                    <div class="comment-actions">
                      <div
                        class="action"
                        :class="{ liked: reply.isLiked }"
                        @click="toggleCommentLike(reply)"
                      >
                        <el-icon><Heart v-if="!reply.isLiked" /><HeartFilled v-else /></el-icon>
                        <span>{{ reply.likeCount || 0 }}</span>
                      </div>
                      <div class="action" @click="startReply(reply, comment)">
                        <el-icon><Edit /></el-icon>
                        <span>回复</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { postApi, commentApi, followApi } from '@/api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import AppHeader from '@/components/AppHeader.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const postId = computed(() => route.params.id)
const post = ref(null)
const loading = ref(false)
const comments = ref([])
const commentsLoading = ref(false)
const commentContent = ref('')
const replyTarget = ref(null)
const parentComment = ref(null)
const commentsRef = ref(null)

const isLoggedIn = computed(() => userStore.isLoggedIn)
const userInfo = computed(() => userStore.userInfo)
const currentUserId = computed(() => userInfo.value?.id)

const fetchPostDetail = async () => {
  loading.value = true
  
  try {
    const res = await postApi.getById(postId.value)
    post.value = res.data
  } catch (error) {
    console.error('获取内容详情失败:', error)
    ElMessage.error('获取内容详情失败')
  } finally {
    loading.value = false
  }
}

const fetchComments = async () => {
  commentsLoading.value = true
  
  try {
    const res = await commentApi.getByPost(postId.value)
    comments.value = res.data || []
  } catch (error) {
    console.error('获取评论失败:', error)
  } finally {
    commentsLoading.value = false
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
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

const toggleFollow = async () => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  try {
    if (post.value.author?.isFollowed) {
      await followApi.unfollow(post.value.author?.id)
      post.value.author.isFollowed = false
    } else {
      await followApi.follow(post.value.author?.id)
      post.value.author.isFollowed = true
    }
    ElMessage.success(post.value.author?.isFollowed ? '关注成功' : '已取消关注')
  } catch (error) {
    console.error('关注失败:', error)
  }
}

const toggleLike = async () => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  try {
    if (post.value.isLiked) {
      await postApi.unlike(postId.value)
      post.value.isLiked = false
      post.value.likeCount = Math.max((post.value.likeCount || 0) - 1, 0)
    } else {
      await postApi.like(postId.value)
      post.value.isLiked = true
      post.value.likeCount = (post.value.likeCount || 0) + 1
    }
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

const toggleFavorite = async () => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  try {
    if (post.value.isFavorited) {
      await postApi.unfavorite(postId.value)
      post.value.isFavorited = false
      post.value.favoriteCount = Math.max((post.value.favoriteCount || 0) - 1, 0)
    } else {
      await postApi.favorite(postId.value)
      post.value.isFavorited = true
      post.value.favoriteCount = (post.value.favoriteCount || 0) + 1
    }
    ElMessage.success(post.value.isFavorited ? '收藏成功' : '已取消收藏')
  } catch (error) {
    console.error('收藏失败:', error)
  }
}

const scrollToComments = () => {
  commentsRef.value?.scrollIntoView({ behavior: 'smooth' })
}

const startReply = (comment, parent = null) => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  replyTarget.value = comment
  parentComment.value = parent || comment
  commentContent.value = `回复 ${comment.user?.nickname || comment.user?.username}: `
  scrollToComments()
}

const submitComment = async () => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  
  try {
    const data = {
      postId: postId.value,
      content: commentContent.value
    }
    
    if (replyTarget.value) {
      data.parentId = parentComment.value?.id
      data.replyToUserId = replyTarget.value.user?.id
    }
    
    await commentApi.create(data)
    ElMessage.success('评论成功')
    commentContent.value = ''
    replyTarget.value = null
    parentComment.value = null
    fetchComments()
    
    post.value.commentCount = (post.value.commentCount || 0) + 1
  } catch (error) {
    console.error('评论失败:', error)
  }
}

const toggleCommentLike = async (comment) => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  
  try {
    if (comment.isLiked) {
      await commentApi.unlike(comment.id)
      comment.isLiked = false
      comment.likeCount = Math.max((comment.likeCount || 0) - 1, 0)
    } else {
      await commentApi.like(comment.id)
      comment.isLiked = true
      comment.likeCount = (comment.likeCount || 0) + 1
    }
  } catch (error) {
    console.error('评论点赞失败:', error)
  }
}

onMounted(() => {
  fetchPostDetail()
  fetchComments()
})
</script>

<style scoped lang="scss">
.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 16px;
}

.detail-content {
  margin-top: 16px;
}

.post-detail {
  padding: 24px;
  margin-bottom: 20px;
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
  
  .author-info {
    display: flex;
    align-items: center;
    gap: 12px;
    cursor: pointer;
    
    .author-detail {
      .author-name {
        font-size: 16px;
        font-weight: 600;
        color: #333;
      }
      
      .post-time {
        font-size: 12px;
        color: #999;
        margin-top: 4px;
      }
    }
  }
}

.post-title {
  font-size: 22px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
  line-height: 1.5;
}

.post-text {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  margin-bottom: 20px;
  white-space: pre-wrap;
}

.post-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 20px;
  
  .post-image {
    max-width: 100%;
    max-height: 400px;
    border-radius: 8px;
    cursor: pointer;
  }
}

.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 20px;
  
  .tag {
    cursor: pointer;
  }
}

.post-stats {
  display: flex;
  gap: 24px;
  padding: 16px 0;
  border-top: 1px solid #f0f0f0;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 20px;
  
  .stat-item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 14px;
    color: #666;
  }
}

.post-actions {
  display: flex;
  gap: 12px;
}

.comments-section {
  padding: 24px;
  
  .section-title {
    font-size: 18px;
    font-weight: 600;
    margin-bottom: 20px;
    padding-bottom: 12px;
    border-bottom: 1px solid #f0f0f0;
  }
  
  .comment-input-section {
    display: flex;
    gap: 12px;
    margin-bottom: 24px;
    padding: 16px;
    background: #fafafa;
    border-radius: 12px;
    
    .input-wrapper {
      flex: 1;
      
      .el-textarea {
        margin-bottom: 12px;
      }
      
      display: flex;
      flex-direction: column;
      align-items: flex-end;
    }
  }
  
  .login-tip {
    text-align: center;
    padding: 30px;
    color: #999;
    font-size: 14px;
    
    a {
      color: #ff2442;
      margin-left: 8px;
    }
  }
}

.loading-more {
  text-align: center;
  padding: 30px;
  color: #999;
}
</style>
