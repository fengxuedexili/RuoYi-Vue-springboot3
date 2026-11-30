/**
 * 图片管理页面    已经弃用。如若查看请看vatti-plus项目
 */
<template>
  <div class="image-management">
    <h1>图片管理</h1>
    
    <!-- 图片上传区域 -->
    <el-upload
      class="upload-demo"
      action="http://localhost:8081/api/upload"
      :headers="headers"
      :on-success="handleUploadSuccess"
      :on-error="handleUploadError"
      :before-upload="beforeUpload"
      :file-list="fileList"
      list-type="picture-card"
      name="file"
      :with-credentials="false"
    >
      <i class="el-icon-plus"></i>
    </el-upload>
    
    <!-- 图片预览对话框 -->
    <el-dialog v-model="dialogVisible" title="图片预览">
      <img width="100%" :src="dialogImageUrl" alt="预览图片" />
    </el-dialog>
    
    <!-- 图片列表 -->
    <div class="image-list">
      <h2>已上传图片</h2>
      <el-row :gutter="20">
        <el-col :span="6" v-for="image in imageList" :key="image.id">
          <div class="image-item">
            <img :src="image.url" alt="" />
            <div class="image-actions">
              <el-button size="small" @click="handlePreview(image)">预览</el-button>
              <el-button size="small" type="danger" @click="handleDelete(image.id)">删除</el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ImageManagement',
  data() {
    return {
      fileList: [],
      imageList: [],
      dialogVisible: false,
      dialogImageUrl: '',
      headers: {
        // 可以在这里添加自定义请求头
      }
    };
  },
  mounted() {
    this.fetchImages();
  },
  methods: {
    fetchImages() {
      fetch('http://localhost:8081/api/images')
        .then(response => response.json())
        .then(data => {
          this.imageList = data.map(item => ({
            id: item.id,
            url: `http://localhost:8081/api/images/${item.id}`
          }));
        })
        .catch(error => {
          console.error('获取图片列表失败:', error);
        });
    },
    beforeUpload(file) {
      const isJPG = file.type === 'image/jpeg';
      const isPNG = file.type === 'image/png';
      const isLt10M = file.size / 1024 / 1024 < 10;

      if (!isJPG && !isPNG) {
        this.$message.error('上传图片只能是 JPG 或 PNG 格式!');
        return false;
      }
      if (!isLt10M) {
        this.$message.error('上传图片大小不能超过 10MB!');
        return false;
      }
      return true;
    },
    handleUploadSuccess(response, uploadFile) {
      console.log('上传成功响应:', response);
      if (response && response.success) {
        this.$message.success({
          message: '上传成功',
          duration: 5000,
          showClose: true
        });
        this.fetchImages();
        this.fileList = [];
      } else {
        this.$message.error({
          message: response && response.message ? response.message : '上传失败',
          duration: 5000,
          showClose: true
        });
      }
    },
    handleUploadError(err, file, fileList) {
      console.error('上传错误详情:', err);
      this.$message.error({
        message: '上传失败: ' + (err.message || '未知错误'),
        duration: 5000,
        showClose: true
      });
    },
    handlePreview(image) {
      this.dialogImageUrl = image.url;
      this.dialogVisible = true;
    },
    handleDelete(id) {
      this.$confirm('确定要删除这张图片吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        fetch(`http://localhost:8081/api/images/${id}`, {
          method: 'DELETE'
        })
        .then(response => response.json())
        .then(data => {
          if (data.success) {
            this.$message.success({
              message: '删除成功',
              duration: 5000,
              showClose: true
            });
            this.fetchImages();
          } else {
            this.$message.error({
              message: '删除失败',
              duration: 5000,
              showClose: true
            });
          }
        })
        .catch(error => {
          console.error('删除失败:', error);
          this.$message.error({
            message: '删除失败',
            duration: 5000,
            showClose: true
          });
        });
      }).catch(() => {
        this.$message.info({
          message: '已取消删除',
          duration: 5000,
          showClose: true
        });
      });
    }
  }
};
</script>

<style scoped>
.image-management {
  padding: 20px;
}

.image-list {
  margin-top: 40px;
}

.image-item {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 10px;
  margin-bottom: 20px;
  text-align: center;
}

.image-item img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 4px;
  margin-bottom: 10px;
}

.image-actions {
  display: flex;
  justify-content: space-around;
}

/* 上传组件样式 */
:deep(.el-upload--picture-card) {
  width: 148px;
  height: 148px;
  line-height: 146px;
}

:deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 148px;
  height: 148px;
}
</style>

<style>
/* 全局样式 - 确保消息提示框置顶并居中 */
.el-message {
  z-index: 99999 !important;
  top: 50% !important;
  left: 50% !important;
  transform: translate(-50%, -50%) !important;
  position: fixed !important;
}

.el-message-box__wrapper {
  z-index: 99999 !important;
}
</style>