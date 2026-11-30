<template>
  <div class="product-center">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1>产品中心</h1>
      <p>探索华帝的优质产品</p>
    </div>

    <!-- 产品分类 -->
    <div class="category-section">
      <div class="container">
        <div class="categories">
          <div
            v-for="category in categoryOptions"
            :key="category.id"
            class="category-item"
            :class="{ active: selectedCategory === category.id }"
            @click="selectCategory(category.id)"
          >
            <div class="category-icon">
              <img
                v-if="category.imageUrl"
                :src="resolveAssetUrl(category.imageUrl)"
                :alt="category.name"
                class="category-img"
                loading="lazy"
              />
              <span v-else>{{ category.icon }}</span>
            </div>
            <div class="category-name">{{ category.name }}</div>
          </div>
        </div>

        <!-- 关键字搜索 -->
        <div class="search-bar">
          <el-input
            v-model="keywordInput"
            placeholder="搜索产品名称"
            clearable
            class="search-input"
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          >
            <template #append>
              <el-button @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </div>

    <!-- 产品列表 -->
    <div class="product-section">
      <div class="container">
        <!-- 加载骨架 -->
        <div v-if="loading" class="product-list">
          <div v-for="n in 8" :key="'skeleton-' + n" class="skeleton-item">
            <el-skeleton animated>
              <template #template>
                <el-skeleton-item variant="image" style="width: 100%; height: 200px" />
                <div style="padding: 20px">
                  <el-skeleton-item variant="h3" style="width: 60%" />
                  <el-skeleton-item variant="text" style="margin-top: 12px" />
                  <el-skeleton-item variant="text" style="width: 40%; margin-top: 12px" />
                </div>
              </template>
            </el-skeleton>
          </div>
        </div>

        <!-- 加载失败 -->
        <div v-else-if="loadError" class="state-block">
          <p>产品数据加载失败，请检查网络后重试</p>
          <el-button type="primary" @click="getList">重新加载</el-button>
        </div>

        <!-- 产品列表 -->
        <div v-else class="product-list">
          <div
            v-for="product in products"
            :key="product.productId"
            class="product-item"
            @click="goToProductDetail(product.productId)"
          >
            <div class="product-image">
              <img
                :src="resolveAssetUrl(product.mainImage)"
                :alt="product.productName"
                loading="lazy"
                @error="handleImgError"
              />
            </div>
            <div class="product-info">
              <h3 class="product-name">{{ product.productName }}</h3>
              <p class="product-desc">{{ product.subtitle || product.productDesc }}</p>
              <div class="product-price">
                {{ product.productPrice != null ? '¥' + product.productPrice : '面议' }}
              </div>
            </div>
          </div>

          <!-- 空态 -->
          <div v-if="products.length === 0" class="no-products">
            <p>暂无符合条件的产品</p>
          </div>
        </div>

        <!-- 分页 -->
        <div class="pagination" v-if="!loading && !loadError && total > 0">
          <el-pagination
            :current-page="query.pageNum"
            :page-size="query.pageSize"
            :page-sizes="[12, 24, 36]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { listPublicProducts, listPublicCategories } from '@/api/cms/public'
import { resolveAssetUrl, FALLBACK_IMAGE } from '@/utils/asset'

const router = useRouter()
const route = useRoute()

// 分类数据（接口返回）+ “全部”
const categories = ref([])
const categoryOptions = computed(() => [
  { id: 0, name: '全部', icon: '🏠', imageUrl: '' },
  ...categories.value.map(item => ({
    id: item.categoryId,
    name: item.categoryName,
    icon: item.icon || '',
    imageUrl: item.imageUrl || ''
  }))
])

// 产品数据
const products = ref([])
const total = ref(0)
const loading = ref(true)
const loadError = ref(false)
const keywordInput = ref('')

// 查询参数
const query = reactive({
  pageNum: 1,
  pageSize: 12,
  categoryId: null,
  keyword: ''
})

const selectedCategory = computed(() => query.categoryId || 0)

// 防止并发请求返回值覆盖
let requestSeq = 0

// 加载产品列表
const getList = async () => {
  const seq = ++requestSeq
  loading.value = true
  loadError.value = false
  try {
    const response = await listPublicProducts({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      categoryId: query.categoryId || undefined,
      productName: query.keyword || undefined
    })
    if (seq !== requestSeq) return
    products.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    if (seq !== requestSeq) return
    console.error('获取产品列表失败:', error)
    products.value = []
    total.value = 0
    loadError.value = true
  } finally {
    if (seq === requestSeq) loading.value = false
  }
}

// 加载分类
const getCategories = async () => {
  try {
    const response = await listPublicCategories()
    categories.value = response.data || []
  } catch (error) {
    console.error('获取产品分类失败:', error)
    categories.value = []
  }
}

// 把当前查询条件写回 URL（刷新/分享后保持状态）
const pushQuery = (patch, resetPage = true) => {
  const next = { ...route.query, ...patch }
  if (resetPage) next.pageNum = 1
  Object.keys(next).forEach(key => {
    if (next[key] === null || next[key] === undefined || next[key] === '') {
      delete next[key]
    }
  })
  router.push({ path: '/product', query: next })
}

const selectCategory = (categoryId) => {
  pushQuery({ categoryId: categoryId === 0 ? undefined : categoryId })
}

const handleSearch = () => {
  const keyword = keywordInput.value.trim()
  pushQuery({ keyword: keyword || undefined })
}

const handleSizeChange = (size) => {
  pushQuery({ pageSize: size })
}

const handleCurrentChange = (current) => {
  pushQuery({ pageNum: current }, false)
}

const goToProductDetail = (productId) => {
  router.push(`/product/${productId}`)
}

const handleImgError = (event) => {
  event.target.onerror = null
  event.target.src = FALLBACK_IMAGE
}

// 监听 URL 查询参数变化（含首次进入）
watch(
  () => route.query,
  (urlParams) => {
    const pageNum = Number(urlParams.pageNum)
    const pageSize = Number(urlParams.pageSize)
    query.pageNum = pageNum > 0 ? pageNum : 1
    query.pageSize = [12, 24, 36].includes(pageSize) ? pageSize : 12
    query.categoryId = urlParams.categoryId ? Number(urlParams.categoryId) : null
    query.keyword = typeof urlParams.keyword === 'string' ? urlParams.keyword : ''
    keywordInput.value = query.keyword
    getList()
  },
  { immediate: true }
)

onMounted(() => {
  getCategories()
})
</script>

<style scoped>
.product-center {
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

.category-section {
  background-color: #fff;
  padding: 40px 0;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.categories {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 40px;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  padding: 20px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.category-item:hover,
.category-item.active {
  background-color: #f0f0f0;
  transform: translateY(-5px);
}

.category-item.active .category-name {
  color: #bf9d5a;
}

.category-icon {
  width: 48px;
  height: 48px;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
}

.category-img {
  width: 48px;
  height: 48px;
  object-fit: contain;
}

.category-name {
  font-size: 16px;
  font-weight: 500;
}

.search-bar {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.search-input {
  max-width: 420px;
}

.product-section {
  padding: 60px 0;
}

.product-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 30px;
  margin-bottom: 40px;
}

.skeleton-item {
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.product-item {
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
}

.product-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.15);
}

.product-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
  background-color: #f5f7fa;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.product-item:hover .product-image img {
  transform: scale(1.05);
}

.product-info {
  padding: 20px;
}

.product-name {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 10px;
  color: #333;
}

.product-desc {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 40px;
}

.product-price {
  font-size: 20px;
  font-weight: 600;
  color: #ff4d4f;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

.no-products,
.state-block {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 0;
  color: #999;
  font-size: 16px;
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

  .category-section {
    padding: 20px 0;
  }

  .categories {
    gap: 8px;
    justify-content: flex-start;
  }

  .category-item {
    padding: 10px;
  }

  .category-icon {
    width: 36px;
    height: 36px;
    font-size: 26px;
  }

  .product-section {
    padding: 30px 0;
  }

  .product-list {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 16px;
  }

  .product-image {
    height: 140px;
  }

  .product-info {
    padding: 12px;
  }

  .product-name {
    font-size: 15px;
  }
}
</style>
