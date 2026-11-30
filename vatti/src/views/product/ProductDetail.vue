<template>
  <div class="detail-page">
    <div class="container">
      <!-- 面包屑 -->
      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/product' }">产品中心</el-breadcrumb-item>
        <el-breadcrumb-item
          v-if="categoryName"
          :to="{ path: '/product', query: { categoryId: product.categoryId } }"
        >
          {{ categoryName }}
        </el-breadcrumb-item>
        <el-breadcrumb-item v-if="product.productName">{{ product.productName }}</el-breadcrumb-item>
      </el-breadcrumb>

      <!-- 加载骨架 -->
      <div v-if="loading" class="skeleton-block">
        <el-skeleton animated :rows="8" />
      </div>

      <!-- 404 -->
      <div v-else-if="notFound" class="not-found">
        <h2>404</h2>
        <p>产品不存在或已下架</p>
        <el-button type="primary" @click="router.push('/product')">返回产品中心</el-button>
      </div>

      <template v-else>
        <div class="detail-main">
          <!-- 图片区 -->
          <div class="gallery">
            <div class="main-image">
              <img
                v-if="currentImage"
                :src="resolveAssetUrl(currentImage)"
                :alt="product.productName"
                @error="handleImgError"
              />
              <div v-else class="no-image">暂无图片</div>
            </div>
            <div class="thumbs" v-if="galleryImages.length > 1">
              <div
                v-for="(image, index) in galleryImages"
                :key="index"
                class="thumb"
                :class="{ active: index === activeIndex }"
                @click="activeIndex = index"
              >
                <img
                  :src="resolveAssetUrl(image)"
                  :alt="product.productName"
                  loading="lazy"
                  @error="handleImgError"
                />
              </div>
            </div>
          </div>

          <!-- 信息区 -->
          <div class="info">
            <h1 class="product-name">{{ product.productName }}</h1>
            <p class="subtitle" v-if="product.subtitle">{{ product.subtitle }}</p>
            <div class="price">
              {{ product.productPrice != null ? '¥' + product.productPrice : '价格面议' }}
            </div>
            <p class="desc">{{ product.productDesc || '暂无产品描述' }}</p>
            <div class="actions">
              <el-button type="primary" @click="router.push('/product')">返回产品列表</el-button>
            </div>
          </div>
        </div>

        <!-- 规格参数 -->
        <div class="detail-section" v-if="specs.length > 0">
          <h3>规格参数</h3>
          <el-table :data="specs" style="width: 100%">
            <el-table-column label="规格名称" prop="specName" />
            <el-table-column label="规格值" prop="specValue" />
          </el-table>
        </div>

        <!-- 产品特点 -->
        <div class="detail-section" v-if="features.length > 0">
          <h3>产品特点</h3>
          <el-table :data="features" style="width: 100%">
            <el-table-column label="特点" prop="specName" />
            <el-table-column label="说明" prop="specValue" />
          </el-table>
        </div>

        <!-- 相关推荐 -->
        <div class="related" v-if="relatedProducts.length > 0">
          <h3>相关推荐</h3>
          <div class="related-list">
            <div
              v-for="item in relatedProducts"
              :key="item.productId"
              class="related-item"
              @click="goDetail(item.productId)"
            >
              <div class="related-image">
                <img
                  :src="resolveAssetUrl(item.mainImage)"
                  :alt="item.productName"
                  loading="lazy"
                  @error="handleImgError"
                />
              </div>
              <p class="related-name">{{ item.productName }}</p>
            </div>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  getPublicProduct,
  listPublicProductSpecs,
  listPublicCategories,
  listPublicProducts
} from '@/api/cms/public'
import { resolveAssetUrl, FALLBACK_IMAGE } from '@/utils/asset'

const route = useRoute()
const router = useRouter()

const product = ref({})
const relatedProducts = ref([])
const categoryName = ref('')
const loading = ref(true)
const notFound = ref(false)
const activeIndex = ref(0)

const splitImages = (value) => {
  if (!value) return []
  return String(value)
    .split(',')
    .map(item => item.trim())
    .filter(Boolean)
}

// 主图 + 轮播图 + 展示图去重
const galleryImages = computed(() => {
  const list = [
    ...splitImages(product.value.mainImage),
    ...splitImages(product.value.carouselImages),
    ...splitImages(product.value.detailImages)
  ]
  return [...new Set(list)]
})

const currentImage = computed(() => galleryImages.value[activeIndex.value] || '')

// 规格 / 特点（type：0 规格，1 特点）
const specs = ref([])
const features = ref([])

const resetState = () => {
  product.value = {}
  specs.value = []
  features.value = []
  relatedProducts.value = []
  categoryName.value = ''
  activeIndex.value = 0
  notFound.value = false
}

// 更新页面 SEO 信息
const updateSeo = (data) => {
  document.title = data.seoTitle || data.productName + ' - 华帝官网'
  const setMeta = (name, content) => {
    let meta = document.querySelector(`meta[name="${name}"]`)
    if (!meta) {
      meta = document.createElement('meta')
      meta.setAttribute('name', name)
      document.head.appendChild(meta)
    }
    meta.setAttribute('content', content || '')
  }
  setMeta('keywords', data.seoKeywords || data.productName)
  setMeta('description', data.seoDescription || data.productDesc || '')
}

const loadCategories = async () => {
  try {
    const response = await listPublicCategories()
    const list = response.data || []
    const matched = list.find(item => String(item.categoryId) === String(product.value.categoryId))
    categoryName.value = matched ? matched.categoryName : ''
  } catch (error) {
    console.error('获取产品分类失败:', error)
  }
}

const loadSpecs = async (productId) => {
  try {
    const response = await listPublicProductSpecs(productId)
    const list = response.data || []
    specs.value = list.filter(item => item.type === 0 || item.type == null)
    features.value = list.filter(item => item.type === 1)
  } catch (error) {
    console.error('获取产品规格失败:', error)
    specs.value = []
    features.value = []
  }
}

const loadRelated = async (data) => {
  if (!data.categoryId) return
  try {
    const response = await listPublicProducts({ pageNum: 1, pageSize: 5, categoryId: data.categoryId })
    relatedProducts.value = (response.rows || [])
      .filter(item => String(item.productId) !== String(data.productId))
      .slice(0, 4)
  } catch (error) {
    console.error('获取相关推荐失败:', error)
  }
}

const getProductDetail = async () => {
  const productId = route.params.id
  if (!productId) {
    notFound.value = true
    loading.value = false
    return
  }
  resetState()
  loading.value = true
  try {
    const response = await getPublicProduct(productId)
    if (!response || !response.data) {
      notFound.value = true
      return
    }
    product.value = response.data
    updateSeo(response.data)
    await Promise.all([loadSpecs(productId), loadCategories()])
    await loadRelated(response.data)
  } catch (error) {
    if (error && error.code === 404) {
      notFound.value = true
    } else {
      console.error('获取产品详情失败:', error)
      notFound.value = true
    }
  } finally {
    loading.value = false
  }
}

const goDetail = (productId) => {
  router.push(`/product/${productId}`)
}

const handleImgError = (event) => {
  event.target.onerror = null
  event.target.src = FALLBACK_IMAGE
}

watch(
  () => route.params.id,
  () => {
    getProductDetail()
  },
  { immediate: true }
)

onBeforeUnmount(() => {
  document.title = '华帝官网'
})
</script>

<style scoped>
.detail-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding: 30px 0 60px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.breadcrumb {
  margin-bottom: 20px;
}

.skeleton-block {
  background-color: #fff;
  border-radius: 8px;
  padding: 30px;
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

.detail-main {
  display: flex;
  gap: 40px;
  background-color: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.gallery {
  width: 50%;
}

.main-image {
  width: 100%;
  aspect-ratio: 1 / 1;
  background-color: #f5f7fa;
  border-radius: 6px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.no-image {
  color: #909399;
}

.thumbs {
  display: flex;
  gap: 10px;
  margin-top: 14px;
  flex-wrap: wrap;
}

.thumb {
  width: 72px;
  height: 72px;
  border: 2px solid transparent;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  background-color: #f5f7fa;
}

.thumb.active {
  border-color: #bf9d5a;
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.info {
  flex: 1;
}

.product-name {
  font-size: 28px;
  color: #333;
  margin-bottom: 10px;
}

.subtitle {
  color: #999;
  margin-bottom: 16px;
}

.price {
  font-size: 28px;
  font-weight: 600;
  color: #ff4d4f;
  margin-bottom: 20px;
}

.desc {
  color: #666;
  line-height: 1.8;
  margin-bottom: 30px;
  white-space: pre-wrap;
}

.detail-section {
  background-color: #fff;
  border-radius: 8px;
  padding: 24px 30px;
  margin-top: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.detail-section h3 {
  font-size: 18px;
  color: #333;
  margin-bottom: 16px;
  border-left: 4px solid #bf9d5a;
  padding-left: 10px;
}

.related {
  margin-top: 20px;
  background-color: #fff;
  border-radius: 8px;
  padding: 24px 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.related h3 {
  font-size: 18px;
  color: #333;
  margin-bottom: 16px;
  border-left: 4px solid #bf9d5a;
  padding-left: 10px;
}

.related-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.related-item {
  cursor: pointer;
  border-radius: 6px;
  overflow: hidden;
  background-color: #fafafa;
  transition: all 0.3s ease;
}

.related-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.related-image {
  height: 160px;
  background-color: #f5f7fa;
}

.related-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.related-name {
  padding: 12px;
  font-size: 14px;
  color: #333;
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

@media screen and (max-width: 768px) {
  .detail-page {
    padding-top: 16px;
  }

  .detail-main {
    flex-direction: column;
    gap: 20px;
    padding: 16px;
  }

  .gallery {
    width: 100%;
  }

  .product-name {
    font-size: 22px;
  }

  .price {
    font-size: 22px;
  }

  .detail-section,
  .related {
    padding: 16px;
  }
}
</style>
