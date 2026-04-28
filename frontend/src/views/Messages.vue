<template>
  <div class="app-container">
    <AppHeader />
    
    <div class="main-content">
      <div class="container">
        <div class="messages-layout card">
          <div class="conversation-list" :class="{ 'conversation-list--collapsed': selectedConversation }">
            <h3 class="section-title">消息</h3>
            
            <div v-if="loading" class="loading-more">
              <el-icon class="is-loading"><Loading /></el-icon>
              加载中...
            </div>
            
            <div v-else-if="conversations.length === 0" class="empty-state">
              <el-icon size="64" color="#ddd"><ChatDotRound /></el-icon>
              <p class="empty-text">暂无消息</p>
            </div>
            
            <div v-else class="conversation-list-wrapper">
              <div
                v-for="conv in conversations"
                :key="conv.id"
                class="conversation-item"
                :class="{ active: selectedConversation?.id === conv.id }"
                @click="selectConversation(conv)"
              >
                <div class="conversation-avatar">
                  <el-avatar :size="48" :src="conv.targetUser?.avatar" class="avatar-medium">
                    <el-icon size="24"><User /></el-icon>
                  </el-avatar>
                  <el-badge
                    v-if="conv.unreadCount > 0"
                    :value="conv.unreadCount"
                    :max="99"
                    class="unread-badge"
                  />
                </div>
                
                <div class="conversation-info">
                  <div class="conversation-header">
                    <span class="user-name">
                      {{ conv.targetUser?.nickname || conv.targetUser?.username }}
                    </span>
                    <span class="last-time">{{ formatTime(conv.lastMessageTime) }}</span>
                  </div>
                  <div class="last-message text-ellipsis">
                    {{ conv.lastMessage || '暂无消息' }}
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <div v-if="selectedConversation" class="chat-window">
            <div class="chat-header">
              <div class="back-btn" @click="selectedConversation = null">
                <el-icon><ArrowLeft /></el-icon>
              </div>
              <div class="chat-user-info" @click="goToUser(selectedConversation.targetUser?.id)">
                <el-avatar :size="36" :src="selectedConversation.targetUser?.avatar" class="avatar-small">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <span class="user-name">
                  {{ selectedConversation.targetUser?.nickname || selectedConversation.targetUser?.username }}
                </span>
              </div>
            </div>
            
            <div class="chat-content" ref="chatContentRef">
              <div v-if="messagesLoading" class="loading-more">
                <el-icon class="is-loading"><Loading /></el-icon>
                加载消息中...
              </div>
              
              <div v-else-if="messages.length === 0" class="empty-state">
                <el-icon size="48" color="#ddd"><ChatDotRound /></el-icon>
                <p class="empty-text">还没有消息，发送一条吧~</p>
              </div>
              
              <div v-else class="message-list">
                <div
                  v-for="msg in messages"
                  :key="msg.id"
                  class="message-item"
                  :class="{ self: msg.fromUserId === currentUserId }"
                >
                  <el-avatar
                    :size="36"
                    :src="msg.fromUser?.avatar"
                    class="message-avatar avatar-small"
                  >
                    <el-icon><User /></el-icon>
                  </el-avatar>
                  <div class="message-content">{{ msg.content }}</div>
                </div>
              </div>
            </div>
            
            <div class="chat-input">
              <el-input
                v-model="messageContent"
                placeholder="输入消息..."
                @keyup.enter="sendMessage"
              >
                <template #append>
                  <el-button :loading="sending" type="primary" @click="sendMessage">
                    发送
                  </el-button>
                </template>
              </el-input>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { messageApi } from '@/api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import AppHeader from '@/components/AppHeader.vue'

const router = useRouter()
const userStore = useUserStore()

const conversations = ref([])
const selectedConversation = ref(null)
const messages = ref([])
const loading = ref(false)
const messagesLoading = ref(false)
const sending = ref(false)
const messageContent = ref('')
const chatContentRef = ref(null)
const page = ref(1)
const size = ref(50)

const isLoggedIn = computed(() => userStore.isLoggedIn)
const userInfo = computed(() => userStore.userInfo)
const currentUserId = computed(() => userInfo.value?.id)

const fetchConversations = async () => {
  loading.value = true
  
  try {
    const res = await messageApi.getConversations()
    conversations.value = res.data || []
  } catch (error) {
    console.error('获取会话列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchMessages = async () => {
  if (!selectedConversation.value) return
  
  messagesLoading.value = true
  
  try {
    const res = await messageApi.getMessages(selectedConversation.value.id, page.value, size.value)
    messages.value = (res.data?.records || []).reverse()
  } catch (error) {
    console.error('获取消息失败:', error)
  } finally {
    messagesLoading.value = false
    
    await nextTick()
    scrollToBottom()
  }
}

const scrollToBottom = () => {
  if (chatContentRef.value) {
    chatContentRef.value.scrollTop = chatContentRef.value.scrollHeight
  }
}

const selectConversation = (conv) => {
  selectedConversation.value = conv
  page.value = 1
  messages.value = []
  fetchMessages()
}

const sendMessage = async () => {
  if (!messageContent.value.trim()) return
  if (!selectedConversation.value?.targetUser) return
  
  sending.value = true
  
  try {
    const res = await messageApi.send({
      toUserId: selectedConversation.value.targetUser.id,
      content: messageContent.value.trim(),
      messageType: 1
    })
    
    messages.value.push(res.data)
    messageContent.value = ''
    
    selectedConversation.value.lastMessage = res.data.content
    selectedConversation.value.lastMessageTime = res.data.createdAt
    
    await nextTick()
    scrollToBottom()
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送失败')
  } finally {
    sending.value = false
  }
}

const formatTime = (time) => {
  if (!time) return ''
  
  const now = dayjs()
  const msgTime = dayjs(time)
  
  if (now.isSame(msgTime, 'day')) {
    return msgTime.format('HH:mm')
  }
  
  if (now.isSame(msgTime, 'week')) {
    return msgTime.format('ddd HH:mm')
  }
  
  if (now.isSame(msgTime, 'year')) {
    return msgTime.format('MM-DD HH:mm')
  }
  
  return msgTime.format('YYYY-MM-DD')
}

const goToUser = (userId) => {
  if (userId) {
    router.push(`/user/${userId}`)
  }
}

watch(selectedConversation, (newVal, oldVal) => {
  if (newVal && newVal !== oldVal) {
    fetchMessages()
  }
})

onMounted(() => {
  if (isLoggedIn.value) {
    fetchConversations()
  }
})
</script>

<style scoped lang="scss">
.container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 16px;
}

.messages-layout {
  display: flex;
  height: calc(100vh - 120px);
  overflow: hidden;
  
  .conversation-list {
    width: 320px;
    border-right: 1px solid #f0f0f0;
    display: flex;
    flex-direction: column;
    
    &--collapsed {
      display: none;
      
      @media (min-width: 768px) {
        display: flex;
      }
    }
    
    .section-title {
      font-size: 18px;
      font-weight: 600;
      padding: 16px 20px;
      margin: 0;
      border-bottom: 1px solid #f0f0f0;
    }
    
    .conversation-list-wrapper {
      flex: 1;
      overflow-y: auto;
    }
  }
  
  .chat-window {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-width: 0;
    
    @media (max-width: 767px) {
      position: fixed;
      top: 60px;
      left: 0;
      right: 0;
      bottom: 0;
      background: #fff;
      z-index: 100;
    }
    
    .chat-header {
      display: flex;
      align-items: center;
      padding: 12px 20px;
      border-bottom: 1px solid #f0f0f0;
      
      .back-btn {
        display: none;
        margin-right: 12px;
        font-size: 20px;
        cursor: pointer;
        color: #666;
        
        @media (max-width: 767px) {
          display: block;
        }
      }
      
      .chat-user-info {
        display: flex;
        align-items: center;
        gap: 10px;
        cursor: pointer;
        
        .user-name {
          font-size: 16px;
          font-weight: 600;
          color: #333;
        }
      }
    }
    
    .chat-content {
      flex: 1;
      padding: 16px;
      overflow-y: auto;
      background: #f9f9f9;
      
      .message-list {
        .message-item {
          display: flex;
          margin-bottom: 16px;
          align-items: flex-end;
          
          &.self {
            flex-direction: row-reverse;
            
            .message-content {
              background: linear-gradient(135deg, #ff2442 0%, #ff6b6b 100%);
              color: #fff;
              border-radius: 18px 18px 4px 18px;
            }
          }
          
          .message-avatar {
            margin: 0 10px;
          }
          
          .message-content {
            max-width: 60%;
            padding: 12px 16px;
            background: #fff;
            border-radius: 18px 18px 18px 4px;
            font-size: 14px;
            line-height: 1.6;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
            word-break: break-word;
          }
        }
      }
    }
    
    .chat-input {
      padding: 16px;
      border-top: 1px solid #f0f0f0;
      background: #fff;
    }
  }
}

.loading-more {
  text-align: center;
  padding: 30px;
  color: #999;
}
</style>
