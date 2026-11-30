<template>
  <el-header>
    <el-menu class="el-menu-demo" mode="horizontal" style="justify-content: center;" router>
      <!-- ==注：<el-menu  router></el-menu> 缺少router会导致路由失效== -->
      <el-menu-item index="/">
        <h2>高端智能厨电</h2>
      </el-menu-item>
      <el-menu-item index="/">首页</el-menu-item>


      <el-sub-menu index="product-menu" @mouseenter="changaView2" @mouseleave="resetView2">
        <el-menu-item index="/product" style="margin-right: 20px;margin-left: 20px;">产品中心</el-menu-item>
        <div :class="[activeClass2]">
          <el-menu-item
            v-for="item in categories"
            :key="item.categoryId"
            :index="'/product?categoryId=' + item.categoryId"
          >
            {{ item.categoryName }}
          </el-menu-item>
          <!-- system/product/list?pageNum=1&pageSize=10&categoryId=6 -->
        </div>
      </el-sub-menu>

      <el-menu-item index="/news" style="margin: 0 20px;">新闻资讯</el-menu-item>


      <el-sub-menu index="service-menu" @mouseenter="changaView3" @mouseleave="resetView3">
        <el-menu-item index="3">服务中心</el-menu-item>
        <div :class="[activeClass3]">
          <el-menu-item index="3-1">预约安装</el-menu-item>
          <el-menu-item index="3-2">预约维修</el-menu-item>
          <el-menu-item index="3-3">进度查询</el-menu-item>
          <el-menu-item index="3-4">售后说明</el-menu-item>
          <el-menu-item index="3-5">联系客服</el-menu-item>
          <el-menu-item index="3-6">常见问题</el-menu-item>
        </div>
      </el-sub-menu>

      <el-sub-menu index="about-menu" @mouseenter="changaView4" @mouseleave="resetView4">
        <el-menu-item index="/about" >关于我们</el-menu-item>
        <div :class="[activeClass4]">
          <el-menu-item index="/about-1">公司简介</el-menu-item>
          <el-menu-item index="/about-2">发展历程</el-menu-item>
          <el-menu-item index="/about-3">公司招聘</el-menu-item>
          <el-menu-item index="/about-4">公司合作</el-menu-item>
        </div>
      </el-sub-menu>

      <el-sub-menu index="buy-menu" @mouseenter="changaView5" @mouseleave="resetView5">
        <el-menu-item index="5" style="margin-right: 20px;margin-left: 20px;">
          <a href="#">购买渠道</a>
        </el-menu-item>
        <div :class="[activeClass5]">
          <el-menu-item index="3-1">天猫旗舰店</el-menu-item>
          <el-menu-item index="3-2">京东旗舰店</el-menu-item>
          <el-menu-item index="3-3">苏宁旗舰店</el-menu-item>
          <el-menu-item index="3-4">国美旗舰店</el-menu-item>
        </div>
      </el-sub-menu>

      <div class="demo-basic--circle" style="position: absolute;right: 30px; width: 100px; text-align: center;">
        <el-sub-menu v-if="isLoggedIn" index="user-menu" @mouseenter="changaView6" @mouseleave="resetView6" style="width: 100%;">
          <div style="cursor: pointer; display: inline-block;">
            <el-avatar>{{ userName }}</el-avatar>
          </div>
          <div :class="[activeClass6]" >
            <el-menu-item index="6-1">用户中心</el-menu-item>
            <el-menu-item @click="handleLogout">注销</el-menu-item>
          </div>
        </el-sub-menu>
        <el-menu-item v-else index="/login" style="width: 100%;">
          <el-avatar>登录</el-avatar>
        </el-menu-item>
      </div>

    </el-menu>
  </el-header>
</template>
  
  <!-- #####################################################     ################################################################## -->
<script>
import { listPublicCategories } from '@/api/cms/public';

export default {
  name: 'index',

  data() {
    return {
      activeClass2: 'hidden',
      activeClass3: 'hidden',
      activeClass4: 'hidden',
      activeClass5: 'hidden',
      activeClass6: 'hidden',
      isLoggedIn: false,
      userName: '登录',
      categories: []
    };
  },

  mounted() {
    // 检查登录状态
    this.checkLoginStatus();
    // 加载产品分类（后台可维护）
    this.fetchCategories();
  },

  methods: {
    fetchCategories() {
      listPublicCategories().then(response => {
        this.categories = response.data || [];
      }).catch(error => {
        console.error('获取产品分类失败:', error);
        this.categories = [];
      });
    },

    checkLoginStatus() {
      const token = localStorage.getItem('token');
      const username = localStorage.getItem('username');
      if (token) {
        this.isLoggedIn = true;
        this.userName = username || '用户';
      } else {
        this.isLoggedIn = false;
        this.userName = '登录';
      }
    },

    handleLogout() {
      // 清除本地存储的token和用户名
      localStorage.removeItem('token');
      localStorage.removeItem('username');
      // 更新登录状态
      this.isLoggedIn = false;
      this.userName = '登录';
      // 跳转到登录页面
      this.$router.push('/login');
    },

    changaView2() {
      this.activeClass2 = 'show'
    },
    resetView2() {
      this.activeClass2 = 'hidden'
    },
    changaView3() {
      this.activeClass3 = 'show'
    },
    resetView3() {
      this.activeClass3 = 'hidden'
    },
    changaView4() {
      this.activeClass4 = 'show'
    },
    resetView4() {
      this.activeClass4 = 'hidden'
    },
    changaView5() {
      this.activeClass5 = 'show'
    },
    resetView5() {
      this.activeClass5 = 'hidden'
    },
    changaView6() {
      this.activeClass6 = 'show'
    },
    resetView6() {
      this.activeClass6 = 'hidden'
    },
  }
}


</script>
  
<style>
a {
  text-decoration: none;
  color: black;
}
.el-menu-item {
    font-size: large;
    z-index: 9999999999999;
    background-color: rgb(255, 255, 255);
  }
  
.show {
  display: block;

}

.hidden {
  display: none;
}
</style>
  
