<template>
  <header class="header">
    <router-link to="/home" class="logo">社交兴趣社区</router-link>
    
    <div class="search-box">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索内容、用户、话题"
        :prefix-icon="Search"
        @keyup.enter="handleSearch"
      />
    </div>
    
    <div class="header-actions">
      <router-link to="/topics">
        <el-tooltip content="话题" placement="bottom">
          <el-icon :size="22" color="#666"><Collection /></el-icon>
        </el-tooltip>
      </router-link>
      
      <router-link to="/messages" v-if="isLoggedIn">
        <el-tooltip content="消息" placement="bottom">
          <el-badge :value="unreadCount" :max="99" is-dot>
            <el-icon :size="22" color="#666"><ChatDotRound /></el-icon>
          </el-badge>
        </el-tooltip>
      </router-link>
      
      <template v-if="isLoggedIn">
        <router-link to="/profile">
          <el-avatar :size="32" :src="userInfo?.avatar" class="avatar-small">
            <el-icon><User /></el-icon>
          </el-avatar>
        </router-link>
      </template>
      <template v-else>
        <router-link to="/login">
          <el-button type="primary" size="small">登录</el-button>
        </router-link>
      </template>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { messageApi } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const searchKeyword = ref('')
const unreadCount = ref(0)

const isLoggedIn = computed(() => userStore.isLoggedIn)
const userInfo = computed(() => userStore.userInfo)

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push(`/search?keyword=${encodeURIComponent(searchKeyword.value)}`)
  }
}

const fetchUnreadCount = async () => {
  if (!isLoggedIn.value) return
  
  try {
    const res = await messageApi.getUnreadCount()
    unreadCount.value = res.data
  } catch (error) {
    console.error('获取未读消息数失败:', error)
  }
}

onMounted(() => {
  if (isLoggedIn.value) {
    fetchUnreadCount()
  }
})
</script>
