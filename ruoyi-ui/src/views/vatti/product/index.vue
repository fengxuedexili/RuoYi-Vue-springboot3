
<!-- http://localhost:5174/product/detail -->
<!-- 产品详情页 -->
<template>
  <div class="product-detail">
    <!-- 产品头部信息 -->
    <div class="product-header">
      <div class="product-images">
        <!-- 缩略图列表 -->
        <div class="thumbnails">
          <div 
            v-for="(image, index) in product.carouselImages.split(',')" 
            :key="index"
            class="thumbnail"
            :class="{ active: activeIndex === index }"
            @click="activeIndex = index"
          >
            <img :src="image" :alt="product.productName" />
          </div>
        </div>
        <!-- 主图片展示 -->
        <div class="main-image">
          <img :src="product.carouselImages.split(',')[activeIndex]" :alt="product.productName" />
        </div>
      </div>
      <div class="product-info">
        <h1 class="product-name">{{ product.productName }}</h1>
        <div class="product-price">
          <span class="price-label">价格：</span>
          <span class="price-value">¥{{ product.productPrice }}</span>
        </div>
        <div class="product-stock">
          <span class="stock-label">库存：</span>
          <span class="stock-value">{{ product.productStock }}件</span>
        </div>
        <div class="product-desc">
          <span class="desc-label">描述：</span>
          <span class="desc-value">{{ product.productDesc }}</span>
        </div>
        <div class="product-actions">
          <el-button type="primary" size="large" class="buy-btn">立即购买</el-button>
          <el-button type="success" size="large" class="add-cart-btn">加入购物车</el-button>
        </div>
      </div>
    </div>
    <!-- 产品详情信息 -->
    <div class="product-details">
      <div class="detail-tabs">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="商品详情" name="detail">
            <div class="detail-content">
              <div 
                v-for="(image, index) in product.detailImages.split(',')" 
                :key="index"
                class="detail-image"
              >
                <img :src="image" :alt="product.productName" />
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="规格参数" name="specs">
            <div class="specs-content">
              <el-table :data="specsList" style="width: 100%">
                <el-table-column prop="name" label="参数名称" width="180" />
                <el-table-column prop="value" label="参数值" />
              </el-table>
            </div>
          </el-tab-pane>
          <el-tab-pane label="售后服务" name="service">
            <div class="service-content">
              <p>7天无理由退换货</p>
              <p>正品保障</p>
              <p>全国联保</p>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script>
import { getProduct } from "@/api/system/product";

export default {
  name: "ProductDetail",
  data() {
    return {
      product: {
        productId: 1,
        productName: "Vatti 华帝燃气灶",
        productPrice: 2999.00,
        productDesc: "华帝燃气灶，高效节能，安全可靠",
        productStock: 100,
        productStatus: "0",
        carouselImages: "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20gas%20stove%20product%20image&image_size=square_hd,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20gas%20stove%20in%20kitchen&image_size=square_hd,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20gas%20stove%20detail&image_size=square_hd",
        detailImages: "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20gas%20stove%20product%20details&image_size=landscape_16_9,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20gas%20stove%20features&image_size=landscape_16_9,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vatti%20gas%20stove%20specifications&image_size=landscape_16_9"
      },
      activeIndex: 0,
      activeTab: "detail",
      specsList: [
        { name: "品牌", value: "Vatti/华帝" },
        { name: "型号", value: "JZT-B866B" },
        { name: "气源", value: "天然气" },
        { name: "灶眼数量", value: "双眼" },
        { name: "面板材质", value: "钢化玻璃" },
        { name: "火力大小", value: "4.5KW及以上" },
        { name: "安装方式", value: "台嵌两用" }
      ]
    };
  },
  created() {
    // 实际项目中，这里应该通过路由参数获取产品ID，然后调用API获取产品详情
    // const productId = this.$route.params.productId;
    // getProduct(productId).then(response => {
    //   this.product = response.data;
    // });
  }
};
</script>

<style scoped>
.product-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.product-header {
  display: flex;
  margin-bottom: 40px;
  background: #fff;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.product-images {
  display: flex;
  margin-right: 40px;
}

.thumbnails {
  display: flex;
  flex-direction: column;
  margin-right: 20px;
}

.thumbnail {
  width: 80px;
  height: 80px;
  margin-bottom: 10px;
  cursor: pointer;
  border: 2px solid #ddd;
  border-radius: 4px;
  overflow: hidden;
}

.thumbnail.active {
  border-color: #409eff;
}

.thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.main-image {
  width: 400px;
  height: 400px;
  border: 1px solid #ddd;
  border-radius: 4px;
  overflow: hidden;
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  flex: 1;
}

.product-name {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #333;
}

.product-price {
  margin-bottom: 15px;
}

.price-label {
  font-size: 14px;
  color: #666;
}

.price-value {
  font-size: 28px;
  font-weight: bold;
  color: #ff4d4f;
  margin-left: 10px;
}

.product-stock {
  margin-bottom: 15px;
}

.stock-label {
  font-size: 14px;
  color: #666;
}

.stock-value {
  font-size: 14px;
  color: #333;
  margin-left: 10px;
}

.product-desc {
  margin-bottom: 30px;
  line-height: 1.5;
}

.desc-label {
  font-size: 14px;
  color: #666;
}

.desc-value {
  font-size: 14px;
  color: #333;
  margin-left: 10px;
}

.product-actions {
  display: flex;
}

.buy-btn {
  width: 150px;
  margin-right: 20px;
}

.add-cart-btn {
  width: 150px;
}

.product-details {
  background: #fff;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.detail-tabs {
  margin-top: 20px;
}

.detail-content {
  padding: 20px 0;
}

.detail-image {
  margin-bottom: 20px;
  text-align: center;
}

.detail-image img {
  max-width: 100%;
  height: auto;
}

.specs-content {
  padding: 20px 0;
}

.service-content {
  padding: 20px 0;
  line-height: 2;
}
</style>