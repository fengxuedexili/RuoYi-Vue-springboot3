<template>
  <div class="news-detail-page">
    <div class="container">
      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/news' }">新闻资讯</el-breadcrumb-item>
        <el-breadcrumb-item v-if="article.title">{{ article.title }}</el-breadcrumb-item>
      </el-breadcrumb>

      <div v-if="loading" class="skeleton-block">
        <el-skeleton animated :rows="10" />
      </div>

      <div v-else-if="notFound" class="not-found">
        <h2>404</h2>
        <p>资讯不存在或已下架</p>
        <el-button type="primary" @click="router.push('/news')">返回资讯列表</el-button>
      </div>

      <template v-else>
        <div class="article-card">
          <h1 class="article-title">{{ article.title }}</h1>
          <div class="article-meta">
            <span v-if="article.author">作者：{{ article.author }}</span>
            <span v-if="article.source">来源：{{ article.source }}</span>
            <span v-if="article.publishTime">发布时间：{{ (article.publishTime || '').slice(0, 10) }}</span>
            <span v-if="article.viewCount != null">浏览：{{ article.viewCount }}</span>
          </div>
          <p class="article-summary" v-if="article.summary">{{ article.summary }}</p>
          <div class="article-cover" v-if="article.coverImage">
            <img
              :src="resolveAssetUrl(article.coverImage)"
              :alt="article.title"
              @error="handleImgError"
            />
          </div>
          <div class="article-content" v-html="article.content"></div>
        </div>

        <div class="actions">
          <el-button type="primary" @click="router.push('/news')">返回资讯列表</el-button>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPublicArticle } from '@/api/cms/public'
import { resolveAssetUrl, FALLBACK_IMAGE } from '@/utils/asset'

const route = useRoute()
const router = useRouter()

const article = ref({})
const loading = ref(true)
const notFound = ref(false)

const updateSeo = (data) => {
  document.title = data.seoTitle || data.title + ' - 华帝官网'
  const setMeta = (name, content) => {
    let meta = document.querySelector(`meta[name="${name}"]`)
    if (!meta) {
      meta = document.createElement('meta')
      meta.setAttribute('name', name)
      document.head.appendChild(meta)
    }
    meta.setAttribute('content', content || '')
  }
  setMeta('keywords', data.seoKeywords || data.title)
  setMeta('description', data.seoDescription || data.summary || '')
}

const getArticleDetail = async () => {
  const articleId = route.params.id
  article.value = {}
  notFound.value = false
  if (!articleId) {
    notFound.value = true
    loading.value = false
    return
  }
  loading.value = true
  try {
    const response = await getPublicArticle(articleId)
    if (!response || !response.data) {
      notFound.value = true
      return
    }
    article.value = response.data
    updateSeo(response.data)
  } catch (error) {
    console.error('获取资讯详情失败:', error)
    notFound.value = true
  } finally {
    loading.value = false
  }
}

const handleImgError = (event) => {
  event.target.onerror = null
  event.target.src = FALLBACK_IMAGE
}

watch(
  () => route.params.id,
  () => {
    getArticleDetail()
  },
  { immediate: true }
)

onBeforeUnmount(() => {
  document.title = '华帝官网'
})
</script>

<style scoped>
.news-detail-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding: 30px 0 60px;
}

.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 20px;
}

.breadcrumb {
  margin-bottom: 20px;
}

.skeleton-block,
.article-card {
  background-color: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.not-found {
  background-color: #fff;
  border-radius: 8px;
  padding: 80px 20px;
  text-align: center;
}

.not-found h2 {
  font-size: 64px;
  color: #bf9d5a;
  margin-bottom: 10px;
}

.not-found p {
  color: #666;
  margin-bottom: 20px;
}

.article-title {
  font-size: 26px;
  color: #333;
  margin-bottom: 16px;
  line-height: 1.4;
}

.article-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  font-size: 13px;
  color: #999;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
  margin-bottom: 20px;
}

.article-summary {
  background-color: #faf7f1;
  border-left: 4px solid #bf9d5a;
  padding: 14px 16px;
  color: #666;
  font-size: 14px;
  line-height: 1.8;
  margin-bottom: 20px;
}

.article-cover img {
  width: 100%;
  max-height: 420px;
  object-fit: cover;
  border-radius: 6px;
  margin-bottom: 20px;
}

.article-content {
  font-size: 15px;
  color: #444;
  line-height: 1.9;
  word-break: break-word;
}

.article-content :deep(img) {
  max-width: 100%;
  height: auto;
}

.actions {
  margin-top: 24px;
  text-align: center;
}

@media screen and (max-width: 768px) {
  .article-card {
    padding: 16px;
  }

  .article-title {
    font-size: 20px;
  }
}
</style>
