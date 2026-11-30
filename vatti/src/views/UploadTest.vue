<template>
  <div class="upload-test">
    <h1>文件上传测试</h1>
    
    <!-- 图片上传区域 -->
    <el-upload
      class="upload-demo"
      action="http://localhost:8080/common/upload"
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
    
    <!-- 上传结果 -->
    <div class="upload-result" v-if="uploadResult">
      <h2>上传结果</h2>
      <pre>{{ uploadResult }}</pre>
    </div>
  </div>
</template>

<script>
export default {
  name: 'UploadTest',
  data() {
    return {
      fileList: [],
      uploadResult: null
    };
  },
  methods: {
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
      this.uploadResult = JSON.stringify(response, null, 2);
      this.$message.success('上传成功');
    },
    handleUploadError(err, file, fileList) {
      console.error('上传错误详情:', err);
      this.$message.error('上传失败: ' + (err.message || '未知错误'));
    }
  }
};
</script>

<style scoped>
.upload-test {
  padding: 20px;
}

.upload-result {
  margin-top: 20px;
  padding: 10px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background-color: #f5f7fa;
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
