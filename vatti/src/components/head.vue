<template>
  <el-header class="site-header">
    <div class="brand" @click="go('/')">
      <h2>高端智能厨电</h2>
    </div>

    <el-menu
      class="site-menu"
      mode="horizontal"
      :ellipsis="false"
      :default-active="activeIndex"
      @select="handleSelect"
    >
      <template v-for="item in navItems" :key="item.key || item.index">
        <el-sub-menu v-if="item.children" :index="item.key">
          <template #title>
            <span class="menu-link" @click.stop="item.path && go(item.path)">
              {{ item.label }}
            </span>
          </template>
          <el-menu-item
            v-for="child in item.children"
            :key="child.index"
            :index="child.index"
          >
            {{ child.label }}
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item v-else :index="item.index">{{ item.label }}</el-menu-item>
      </template>

      <div class="user-area">
        <el-sub-menu v-if="isLoggedIn" index="user">
          <template #title>
            <el-avatar class="user-avatar">{{ userName }}</el-avatar>
          </template>
          <el-menu-item index="user-center">用户中心</el-menu-item>
          <el-menu-item index="logout" @click="handleLogout">注销</el-menu-item>
        </el-sub-menu>
        <el-menu-item v-else index="/login">
          <el-avatar class="user-avatar">登录</el-avatar>
        </el-menu-item>
      </div>
    </el-menu>
  </el-header>
</template>

<script>
import { listPublicCategories } from '@/api/cms/public';

export default {
  name: 'SiteHeader',

  data() {
    return {
      isLoggedIn: false,
      userName: '',
      categories: [],
      staticNav: [
        { index: '/', label: '首页' },
        { key: 'product', label: '产品中心', path: '/product' },
        { index: '/news', label: '新闻资讯' },
        {
          key: 'service',
          label: '服务中心',
          children: [
            { index: 'service-install', label: '预约安装' },
            { index: 'service-repair', label: '预约维修' },
            { index: 'service-progress', label: '进度查询' },
            { index: 'service-after-sale', label: '售后说明' },
            { index: 'service-contact', label: '联系客服' },
            { index: 'service-faq', label: '常见问题' }
          ]
        },
        {
          key: 'about',
          label: '关于我们',
          path: '/about',
          children: [
            { index: '/about-1', label: '公司简介' },
            { index: '/about-2', label: '发展历程' },
            { index: '/about-3', label: '公司招聘' },
            { index: '/about-4', label: '公司合作' }
          ]
        },
        {
          key: 'buy',
          label: '购买渠道',
          children: [
            { index: 'buy-tmall', label: '天猫旗舰店' },
            { index: 'buy-jd', label: '京东旗舰店' },
            { index: 'buy-suning', label: '苏宁旗舰店' },
            { index: 'buy-gome', label: '国美旗舰店' }
          ]
        }
      ]
    };
  },

  computed: {
    navItems() {
      return this.staticNav.map(item => {
        if (item.key !== 'product') {
          return item;
        }
        return {
          ...item,
          children: [
            { index: '/product', label: '全部产品' },
            ...this.categories.map(category => ({
              index: `/product?categoryId=${category.categoryId}`,
              label: category.categoryName
            }))
          ]
        };
      });
    },

    activeIndex() {
      const path = this.$route.path;
      if (path.startsWith('/product')) return '/product';
      if (path.startsWith('/news')) return '/news';
      if (path.startsWith('/about')) return '/about';
      return path;
    }
  },

  watch: {
    $route() {
      this.checkLoginStatus();
    }
  },

  mounted() {
    this.checkLoginStatus();
    this.fetchCategories();
  },

  methods: {
    fetchCategories() {
      listPublicCategories()
        .then(response => {
          this.categories = response.data || [];
        })
        .catch(() => {
          this.categories = [];
        });
    },

    checkLoginStatus() {
      const token = localStorage.getItem('token');
      this.isLoggedIn = Boolean(token);
      this.userName = token ? (localStorage.getItem('username') || '用户') : '';
    },

    handleSelect(index) {
      // 仅真实路径跳转，占位菜单不触发路由
      if (index && index.startsWith('/')) {
        this.go(index);
      }
    },

    go(path) {
      if (path !== this.$route.fullPath) {
        this.$router.push(path);
      }
    },

    handleLogout() {
      localStorage.removeItem('token');
      localStorage.removeItem('username');
      this.checkLoginStatus();
      this.$router.push('/login');
    }
  }
};
</script>

<style scoped>
.site-header {
  display: flex;
  align-items: center;
  padding: 0 24px;
  background-color: #fff;
  border-bottom: 1px solid #ebeef5;
}

.brand {
  margin-right: 8px;
  white-space: nowrap;
  cursor: pointer;
}

.brand h2 {
  margin: 0;
  font-size: 22px;
  color: #303133;
}

.site-menu {
  position: relative;
  flex: 1;
  justify-content: center;
  padding-right: 110px;
  border-bottom: none;
}

.site-menu :deep(.el-menu-item),
.site-menu :deep(.el-sub-menu__title) {
  font-size: 17px;
}

.menu-link {
  cursor: pointer;
}

.user-area {
  position: absolute;
  top: 0;
  right: 0;
  display: flex;
  align-items: center;
  height: 100%;
}

.user-avatar {
  cursor: pointer;
}
</style>
