<template>
  <div class="news-page">
    <div class="page-header">
      <h1>新闻资讯</h1>
      <p>了解华帝最新动态与行业资讯</p>
    </div>

    <div class="container">
      <!-- 分类 -->
      <div class="news-categories">
        <div
          v-for="item in categoryOptions"
          :key="item.categoryId"
          class="news-category"
          :class="{ active: selectedCategoryId === item.categoryId }"
          @click="selectCategory(item.categoryId)"
        >
          {{ item.categoryName }}
        </div>
      </div>

      <!-- 加载骨架 -->
      <div v-if="loading" class="news-list">
        <div v-for="n in 4" :key="'skeleton-' + n" class="news-item">
          <el-skeleton animated>
            <template #template>
              <el-skeleton-item variant="image" style="width: 100%; height: 180px" />
              <div style="padding: 16px">
                <el-skeleton-item variant="h3" style="width: 70%" />
                <el-skeleton-item variant="text" style="margin-top: 12px" />
              </div>
            </template>
          </el-skeleton>
        </div>
      </div>

      <!-- 加载失败 -->
      <div v-else-if="loadError" class="state-block">
        <p>资讯加载失败，请稍后重试</p>
        <el-button type="primary" @click="getList">重新加载</el-button>
      </div>

      <template v-else>
        <div class="news-list">
          <div
            v-for="item in articles"
            :key="item.articleId"
            class="news-item"
            @click="goDetail(item.articleId)"
          >
            <div class="news-cover">
              <img
                :src="resolveAssetUrl(item.coverImage)"
                :alt="item.title"
                loading="lazy"
                @error="handleImgError"
              />
            </div>
            <div class="news-info">
              <h3 class="news-title">{{ item.title }}</h3>
              <p class="news-summary">{{ item.summary }}</p>
              <div class="news-meta">
                <span>{{ (item.publishTime || '').slice(0, 10) }}</span>
                <span v-if="item.author">{{ item.author }}</span>
              </div>
            </div>
          </div>

          <div v-if="articles.length === 0" class="no-news">暂无资讯</div>
        </div>

        <div class="pagination" v-if="total > 0">
          <el-pagination
            :current-page="query.pageNum"
            :page-size="query.pageSize"
            layout="total, prev, pager, next"
            :total="total"
            @current-change="handleCurrentChange"
          />
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { listPublicArticles, listPublicArticleCategories } from '@/api/cms/public'
import { resolveAssetUrl, FALLBACK_IMAGE } from '@/utils/asset'

const router = useRouter()
const route = useRoute()

const categories = ref([])
const categoryOptions = computed(() => [
  { categoryId: 0, categoryName: '全部' },
  ...categories.value.map(item => ({ categoryId: item.categoryId, categoryName: item.categoryName }))
])

const articles = ref([])
const total = ref(0)
const loading = ref(true)
const loadError = ref(false)

const query = reactive({
  pageNum: 1,
  pageSize: 8,
  categoryId: null
})

const selectedCategoryId = computed(() => query.categoryId || 0)

let requestSeq = 0

const getList = async () => {
  const seq = ++requestSeq
  loading.value = true
  loadError.value = false
  try {
    const response = await listPublicArticles({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      categoryId: query.categoryId || undefined
    })
    if (seq !== requestSeq) return
    articles.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    if (seq !== requestSeq) return
    console.error('获取资讯列表失败:', error)
    articles.value = []
    total.value = 0
    loadError.value = true
  } finally {
    if (seq === requestSeq) loading.value = false
  }
}

const getCategories = async () => {
  try {
    const response = await listPublicArticleCategories()
    categories.value = response.data || []
  } catch (error) {
    console.error('获取资讯分类失败:', error)
    categories.value = []
  }
}

const pushQuery = (patch, resetPage = true) => {
  const next = { ...route.query, ...patch }
  if (resetPage) next.pageNum = 1
  Object.keys(next).forEach(key => {
    if (next[key] === null || next[key] === undefined || next[key] === '') {
      delete next[key]
    }
  })
  router.push({ path: '/news', query: next })
}

const selectCategory = (categoryId) => {
  pushQuery({ categoryId: categoryId === 0 ? undefined : categoryId })
}

const handleCurrentChange = (current) => {
  pushQuery({ pageNum: current }, false)
}

const goDetail = (articleId) => {
  router.push(`/news/${articleId}`)
}

const handleImgError = (event) => {
  event.target.onerror = null
  event.target.src = FALLBACK_IMAGE
}

watch(
  () => route.query,
  (urlParams) => {
    const pageNum = Number(urlParams.pageNum)
    query.pageNum = pageNum > 0 ? pageNum : 1
    query.categoryId = urlParams.categoryId ? Number(urlParams.categoryId) : null
    getList()
  },
  { immediate: true }
)

onMounted(() => {
  getCategories()
})
</script>

<style scoped>
.news-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.page-header {
  background-color: #333;
  color: #fff;
  padding: 60px 0;
  text-align: center;
}

.page-header h1 {
  font-size: 36px;
  margin-bottom: 10px;
}

.page-header p {
  font-size: 18px;
  opacity: 0.8;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px 60px;
}

.news-categories {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 24px;
}

.news-category {
  padding: 8px 20px;
  background-color: #fff;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  color: #555;
  transition: all 0.3s ease;
}

.news-category:hover,
.news-category.active {
  background-color: #bf9d5a;
  color: #fff;
}

.news-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
}

.news-item {
  display: flex;
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.06);
}

.news-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.12);
}

.news-cover {
  width: 220px;
  height: 160px;
  flex-shrink: 0;
  background-color: #eee;
}

.news-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.news-info {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.news-title {
  font-size: 17px;
  color: #333;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.news-summary {
  font-size: 13px;
  color: #888;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
}

.news-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #bbb;
  margin-top: 10px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 36px;
}

.no-news,
.state-block {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 0;
  color: #999;
}

.state-block .el-button {
  margin-top: 16px;
}

@media screen and (max-width: 768px) {
  .page-header {
    padding: 36px 0;
  }

  .page-header h1 {
    font-size: 26px;
  }

  .news-list {
    grid-template-columns: 1fr;
  }

  .news-cover {
    width: 140px;
    height: 120px;
  }
}
</style>
