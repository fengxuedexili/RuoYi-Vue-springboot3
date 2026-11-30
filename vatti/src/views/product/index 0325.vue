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
        <div class="product-list">
          <div 
            v-for="product in filteredProducts" 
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
import { ref, onMounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';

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
const products = ref([
  {
    productId: 1,
    productName: 'Vatti 华帝燃气灶',
    productPrice: 2999.00,
    productDesc: '华帝燃气灶，高效节能，安全可靠',
    mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20gas%20stove%20product%20image&image_size=square_hd',
    categoryId: 2
  },
  {
    productId: 2,
    productName: 'Vatti 华帝油烟机',
    productPrice: 3999.00,
    productDesc: '华帝油烟机，强劲吸力，静音设计',
    mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20range%20hood%20product%20image&image_size=square_hd',
    categoryId: 1
  },
  {
    productId: 3,
    productName: 'Vatti 华帝消毒柜',
    productPrice: 1999.00,
    productDesc: '华帝消毒柜，高温消毒，健康保障',
    mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20disinfector%20product%20image&image_size=square_hd',
    categoryId: 4
  },
  {
    productId: 4,
    productName: 'Vatti 华帝热水器',
    productPrice: 2499.00,
    productDesc: '华帝热水器，快速加热，恒温出水',
    mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20water%20heater%20product%20image&image_size=square_hd',
    categoryId: 8
  },
  {
    productId: 5,
    productName: 'Vatti 华帝洗碗机',
    productPrice: 4999.00,
    productDesc: '华帝洗碗机，智能清洗，省水省电',
    mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20dishwasher%20product%20image&image_size=square_hd',
    categoryId: 3
  },
  {
    productId: 6,
    productName: 'Vatti 华帝集成灶',
    productPrice: 5999.00,
    productDesc: '华帝集成灶，一体设计，功能强大',
    mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20integrated%20stove%20product%20image&image_size=square_hd',
    categoryId: 7
  },
  {
    productId: 7,
    productName: 'Vatti 华帝嵌入式烤箱',
    productPrice: 3499.00,
    productDesc: '华帝嵌入式烤箱，精准温控，烘焙专家',
    mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20built-in%20oven%20product%20image&image_size=square_hd',
    categoryId: 5
  },
  {
    productId: 8,
    productName: 'Vatti 华帝嵌入式蒸箱',
    productPrice: 2999.00,
    productDesc: '华帝嵌入式蒸箱，营养蒸制，健康饮食',
    mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20built-in%20steamer%20product%20image&image_size=square_hd',
    categoryId: 6
  }
]);

// 当前选中的分类
const selectedCategory = ref(0);

// 过滤后的产品列表
const filteredProducts = ref([]);

// 分页数据
const currentPage = ref(1);
const pageSize = ref(12);
const total = ref(0);

// 选择分类
const selectCategory = (categoryId) => {
  selectedCategory.value = categoryId;
  filterProducts();
  // 实际项目中，这里应该根据分类ID获取产品列表
};

// 过滤产品
const filterProducts = () => {
  if (selectedCategory.value === 0) {
    filteredProducts.value = products.value;
  } else {
    filteredProducts.value = products.value.filter(product => product.categoryId === selectedCategory.value);
  }
  total.value = filteredProducts.value.length;
  currentPage.value = 1; // 重置到第一页
};

// 跳转到产品详情
const goToProductDetail = (productId) => {
  router.push(`/product/${productId}`);
};

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size;
};

const handleCurrentChange = (current) => {
  currentPage.value = current;
};

// 监听路由参数变化
watch(() => route.query.category, (newCategory) => {
  if (newCategory) {
    selectedCategory.value = parseInt(newCategory);
  } else {
    selectedCategory.value = 0;
  }
  filterProducts();
}, { immediate: true });

// 生命周期
onMounted(() => {
  // 实际项目中，这里应该从后端获取产品列表
  console.log('Product center mounted');
  filterProducts();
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
</style>