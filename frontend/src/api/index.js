import request from '@/utils/request'

export const userApi = {
  login(data) {
    return request.post('/auth/login', data)
  },
  
  register(data) {
    return request.post('/auth/register', data)
  },
  
  getCurrentUser() {
    return request.get('/users/current')
  },
  
  getUserById(id) {
    return request.get(`/users/${id}`)
  },
  
  updateUser(data) {
    return request.put('/users/current', data)
  },
  
  searchUsers(keyword, page = 1, size = 20) {
    return request.get('/users/search', {
      params: { keyword, page, size }
    })
  }
}

export const postApi = {
  create(data) {
    return request.post('/posts', data)
  },
  
  getById(id) {
    return request.get(`/posts/${id}`)
  },
  
  getByUser(userId, page = 1, size = 20) {
    return request.get(`/posts/user/${userId}`, {
      params: { page, size }
    })
  },
  
  getByTopic(topicId, page = 1, size = 20) {
    return request.get(`/posts/topic/${topicId}`, {
      params: { page, size }
    })
  },
  
  getHot(page = 1, size = 20) {
    return request.get('/posts/hot', {
      params: { page, size }
    })
  },
  
  getRecommend(page = 1, size = 20) {
    return request.get('/posts/recommend', {
      params: { page, size }
    })
  },
  
  getFollowing(page = 1, size = 20) {
    return request.get('/posts/following', {
      params: { page, size }
    })
  },
  
  search(keyword, page = 1, size = 20) {
    return request.get('/posts/search', {
      params: { keyword, page, size }
    })
  },
  
  delete(id) {
    return request.delete(`/posts/${id}`)
  },
  
  like(id) {
    return request.post(`/posts/${id}/like`)
  },
  
  unlike(id) {
    return request.delete(`/posts/${id}/like`)
  },
  
  favorite(id) {
    return request.post(`/posts/${id}/favorite`)
  },
  
  unfavorite(id) {
    return request.delete(`/posts/${id}/favorite`)
  },
  
  getFavorites(page = 1, size = 20) {
    return request.get('/posts/favorites', {
      params: { page, size }
    })
  }
}

export const commentApi = {
  create(data) {
    return request.post('/comments', data)
  },
  
  delete(id) {
    return request.delete(`/comments/${id}`)
  },
  
  getByPost(postId) {
    return request.get(`/comments/post/${postId}`)
  },
  
  like(id) {
    return request.post(`/comments/${id}/like`)
  },
  
  unlike(id) {
    return request.delete(`/comments/${id}/like`)
  }
}

export const followApi = {
  follow(followingId) {
    return request.post(`/follows/${followingId}`)
  },
  
  unfollow(followingId) {
    return request.delete(`/follows/${followingId}`)
  },
  
  getFollowers(userId) {
    return request.get(`/follows/followers/${userId}`)
  },
  
  getFollowing(userId) {
    return request.get(`/follows/following/${userId}`)
  },
  
  check(followingId) {
    return request.get(`/follows/check/${followingId}`)
  }
}

export const messageApi = {
  send(data) {
    return request.post('/messages', null, {
      params: data
    })
  },
  
  getConversations() {
    return request.get('/messages/conversations')
  },
  
  getMessages(conversationId, page = 1, size = 20) {
    return request.get(`/messages/conversation/${conversationId}`, {
      params: { page, size }
    })
  },
  
  getUnreadCount() {
    return request.get('/messages/unread-count')
  }
}

export const topicApi = {
  getHot(page = 1, size = 20) {
    return request.get('/topics/hot', {
      params: { page, size }
    })
  },
  
  search(keyword, page = 1, size = 20) {
    return request.get('/topics/search', {
      params: { keyword, page, size }
    })
  },
  
  getById(id) {
    return request.get(`/topics/${id}`)
  },
  
  follow(id) {
    return request.post(`/topics/${id}/follow`)
  },
  
  unfollow(id) {
    return request.delete(`/topics/${id}/follow`)
  }
}
