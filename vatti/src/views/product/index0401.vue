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
            v-for="category in categories" 
            :key="category.id"
            class="category-item"
            @click="selectCategory(category.id)"
          >
            <div class="category-icon">{{ category.icon }}</div>
            <div class="category-name">{{ category.name }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 产品列表 -->
    <div class="product-section">
      <div class="container">
        <div class="product-list" v-loading="loading">
          <div 
            v-for="product in products" 
            :key="product.productId"
            class="product-item"
            @click="goToProductDetail(product.productId)"
          >
            <div class="product-image">
              <img :src="product.mainImage" :alt="product.productName" />
            </div>
            <div class="product-info">
              <h3 class="product-name">{{ product.productName }}</h3>
              <p class="product-desc">{{ product.productDesc }}</p>
              <div class="product-price">¥{{ product.productPrice }}</div>
            </div>
          </div>
          <div v-if="products.length === 0 && !loading" class="no-products">
            <p>暂无产品数据</p>
          </div>
        </div>

        <!-- 分页 -->
        <div class="pagination">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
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
import { ref, onMounted, watch, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { listProduct } from "@/api/system/product";
import { ElMessage } from "element-plus";

const router = useRouter();
const route = useRoute();

// 分类数据
const categories = ref([
  { id: 0, name: '全部', icon: '🏠' },
  { id: 1, name: '抽油烟机', icon: '💨' },
  { id: 2, name: '嵌入式灶具', icon: '🔥' },
  { id: 3, name: '嵌入式洗碗机', icon: '🍽️' },
  { id: 4, name: '嵌入式消毒柜', icon: '🧼' },
  { id: 5, name: '嵌入式烤箱', icon: '🍞' },
  { id: 6, name: '嵌入式蒸箱', icon: '蒸' },
  { id: 7, name: '后厨房', icon: '🍳' },
  { id: 8, name: '净水器', icon: '💧' }
]);

// 产品数据
const products = ref([]);
const loading = ref(true);

// 查询参数
const queryParams = ref({
  pageNum: 1,
  pageSize: 12,
  productName: null,
  productStatus: null,
  categoryId: null
});

// 当前选中的分类
const selectedCategory = ref(0);

// 分页数据
const currentPage = ref(1);
const pageSize = ref(12);
const total = ref(0);

// 从URL中获取查询参数
const getQueryParamsFromUrl = () => {
  const urlParams = new URLSearchParams(window.location.search);
  const categoryId = urlParams.get('categoryId');
  const pageNum = urlParams.get('pageNum');
  const pageSizeVal = urlParams.get('pageSize');
  
  if (categoryId) {
    queryParams.value.categoryId = categoryId;
    selectedCategory.value = parseInt(categoryId);
  }
  if (pageNum) {
    queryParams.value.pageNum = parseInt(pageNum);
    currentPage.value = parseInt(pageNum);
  }
  if (pageSizeVal) {
    queryParams.value.pageSize = parseInt(pageSizeVal);
    pageSize.value = parseInt(pageSizeVal);
  }
};

// 查询产品列表
const getList = () => {
  loading.value = true;
  console.log('查询参数:', queryParams.value);
  listProduct(queryParams.value).then(response => {
    console.log('产品列表数据:', response);
    
    // 处理后端返回的数据
    if (response && 'rows' in response) {
      products.value = response.rows || [];
      total.value = response.total || 0;
      console.log('处理后的数据:', products.value);
      console.log('处理后的总条数:', total.value);
    } else {
      console.error('后端返回的数据结构不正确:', response);
      products.value = [];
      total.value = 0;
    }
    
    loading.value = false;
  }).catch(error => {
    console.error('获取产品列表失败:', error);
    ElMessage.error('获取产品列表失败，请稍后重试');
    loading.value = false;
  });
};

// 选择分类
const selectCategory = (categoryId) => {
  selectedCategory.value = categoryId;
  queryParams.value.categoryId = categoryId === 0 ? null : categoryId;
  queryParams.value.pageNum = 1;
  currentPage.value = 1;
  getList();
};

// 跳转到产品详情
const goToProductDetail = (productId) => {
  router.push(`/product/${productId}`);
};

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size;
  queryParams.value.pageSize = size;
  queryParams.value.pageNum = 1;
  getList();
};

const handleCurrentChange = (current) => {
  currentPage.value = current;
  queryParams.value.pageNum = current;
  getList();
};

// 监听路由参数变化
watch(() => route.query.categoryId, (newVal) => {
  if (newVal) {
    selectedCategory.value = parseInt(newVal);
    queryParams.value.categoryId = newVal;
  } else {
    selectedCategory.value = 0;
    queryParams.value.categoryId = null;
  }
  queryParams.value.pageNum = 1;
  currentPage.value = 1;
  getList();
}, { immediate: true });

// 生命周期
onMounted(() => {
  getQueryParamsFromUrl();
  getList();
});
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

.category-item:hover {
  background-color: #f0f0f0;
  transform: translateY(-5px);
}

.category-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.category-name {
  font-size: 16px;
  font-weight: 500;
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

.no-products {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 0;
  color: #999;
  font-size: 16px;
}
</style>