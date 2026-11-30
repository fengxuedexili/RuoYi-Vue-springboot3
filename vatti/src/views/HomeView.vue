<template>
  <div>
    <!-- 轮播图（后台可配置，无数据时使用默认图） -->
    <div>
      <el-carousel :interval="4000" height="750px">
        <el-carousel-item v-for="(item, index) in banners" :key="item.bannerId || index">
          <img
            :src="resolveAssetUrl(item.imageUrl)"
            :alt="item.title || '轮播图'"
            class="image"
            :style="{ cursor: item.linkUrl ? 'pointer' : 'default' }"
            @click="handleBannerClick(item)"
          />
        </el-carousel-item>
      </el-carousel>
    </div>

    <div>
      <el-row>
        <el-col :span="12">
          <img src="@/assets/images/home_4.jpg">
          <div class="home-p-title">
            <span class="zh">抽油烟机</span><br>
            <span class="en">KITCHEN VENTILATOR</span>
          </div>
        </el-col>
        <el-col :span="12">
          <img src="@/assets/images/home_5.jpg">
          <div class="home-p-title">
            <span class="zh">嵌入式灶具</span><br>
            <span class="en">KITCHEN RANGE</span>
          </div>
        </el-col>
      </el-row>

      <el-row>
        <el-col :span="12">
          <img src="@/assets/images/home_7.jpg">
          <div class="home-p-title">
            <span class="zh white">嵌入式洗碗机</span><br>
            <span class="en">DISHWASHER</span>
          </div>
        </el-col>
        <el-col :span="12">
          <img src="@/assets/images/home_8.jpg">
          <div class="home-p-title">
            <span class="zh">净水器</span><br>
            <span class="en">WATER HEATER</span>
          </div>
        </el-col>
      </el-row>

      <el-row>
        <el-col :span="24">
          <img src="@/assets/images/home_9.jpg">
          <div class="home-p-title" style="bottom: 40%;text-align:left;left: 5%;">
            <span class="zh">最新资讯与活动尽在掌握，全方位服务为您的美味厨房生活保驾护航</span><br>
            <span class="en"> Contain the latest information and activities,a full range of services to escort your
              delicious kitchen life. </span>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 新闻资讯（后台发布后自动展示） -->
    <div class="news-section">
      <div class="news-inner">
        <div class="news-header">
          <h2>新闻资讯</h2>
          <router-link to="/news" class="news-more">查看更多 &gt;</router-link>
        </div>
        <div class="news-list" v-if="articles.length > 0">
          <div
            v-for="item in articles"
            :key="item.articleId"
            class="news-item"
            @click="$router.push('/news/' + item.articleId)"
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
              <span class="news-date">{{ (item.publishTime || '').slice(0, 10) }}</span>
            </div>
          </div>
        </div>
        <p class="news-empty" v-else>暂无资讯</p>
      </div>
    </div>
  </div>
</template>

<script>
import { listPublicBanners, listPublicArticles } from '@/api/cms/public'
import { resolveAssetUrl, FALLBACK_IMAGE } from '@/utils/asset'

// 后台无轮播数据时的默认图（使用本地资源，避免外链失效）
const DEFAULT_BANNERS = [
  { bannerId: 'default-0', imageUrl: new URL('../assets/1.jpg', import.meta.url).href, linkUrl: '' },
  { bannerId: 'default-1', imageUrl: new URL('../assets/2.jpg', import.meta.url).href, linkUrl: '' },
  { bannerId: 'default-2', imageUrl: new URL('../assets/3.jpg', import.meta.url).href, linkUrl: '' },
  { bannerId: 'default-3', imageUrl: new URL('../assets/4.jpg', import.meta.url).href, linkUrl: '' }
]

export default {
  name: 'index',
  data() {
    return {
      banners: DEFAULT_BANNERS,
      articles: []
    }
  },
  mounted() {
    this.fetchBanners()
    this.fetchArticles()
  },
  methods: {
    resolveAssetUrl,
    fetchBanners() {
      listPublicBanners({ position: 'home' }).then(response => {
        const list = response.data || []
        this.banners = list.length > 0
          ? list.map(item => ({
              bannerId: item.bannerId,
              imageUrl: item.imageUrl,
              linkUrl: item.linkUrl,
              title: item.title
            }))
          : DEFAULT_BANNERS
      }).catch(error => {
        console.error('获取轮播图失败，使用默认图片:', error)
        this.banners = DEFAULT_BANNERS
      })
    },
    fetchArticles() {
      listPublicArticles({ pageNum: 1, pageSize: 3 }).then(response => {
        this.articles = response.rows || []
      }).catch(error => {
        console.error('获取资讯失败:', error)
        this.articles = []
      })
    },
    handleBannerClick(item) {
      if (!item.linkUrl) return
      if (/^https?:\/\//i.test(item.linkUrl)) {
        window.open(item.linkUrl, '_blank')
      } else {
        this.$router.push(item.linkUrl)
      }
    },
    handleImgError(event) {
      event.target.onerror = null
      event.target.src = FALLBACK_IMAGE
    }
  }
}
</script>

<style>
.image {
  /* 图片自适应 */
  z-index: -1;
  width: 100%;
  height: 100%;
  object-fit: fill;
}

img {
  z-index: -1;
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.home-p-title {
  position: absolute;
  bottom: 5%;
  text-align: center;
  width: 50%;
  transition: all 0.3s ease;
  cursor: pointer;
}

.home-p-title:hover {
  transform: scale(1.05);
}

.home-p-title:hover .zh {
  color: #bf9d5a;
}

.home-p-title:hover .en {
  color: #000;
}

.zh {
  display: block;
  color: #000;
  font-size: x-large;
}

.en {
  display: block;
  color: #bf9d5a;
  font-weight: bold;
  margin-top: -10px;
}

/* 新闻资讯区块 */
.news-section {
  background-color: #f7f7f7;
  padding: 60px 0;
}

.news-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.news-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 26px;
}

.news-header h2 {
  font-size: 28px;
  color: #333;
  border-left: 4px solid #bf9d5a;
  padding-left: 12px;
}

.news-more {
  color: #bf9d5a;
  font-size: 14px;
  text-decoration: none;
}

.news-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.news-item {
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
  height: 180px;
  background-color: #eee;
}

.news-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.news-info {
  padding: 16px;
}

.news-title {
  font-size: 16px;
  color: #333;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 44px;
}

.news-summary {
  font-size: 13px;
  color: #888;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 10px;
}

.news-date {
  font-size: 12px;
  color: #bbb;
}

.news-empty {
  color: #999;
  text-align: center;
  padding: 40px 0;
}

@media screen and (max-width: 768px) {
  .news-list {
    grid-template-columns: 1fr;
  }

  .news-section {
    padding: 30px 0;
  }
}
</style>
