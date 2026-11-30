
<template>
  <div class="app-container">
    
    <!-- 数据调试区域 -->
     <!-- 
    <div v-if="debugData" style="margin-bottom: 20px; padding: 10px; background-color: #f5f5f5; border-radius: 4px;">
      <h3>调试信息</h3>
      <p>查询参数: {{ queryParams }}</p>
      <p>产品列表数据: {{ productList }}</p>
      <p>总条数: {{ total }}</p>
      <p>产品列表长度: {{ productList.length }}</p>
    </div> -->

<!-- 产品列表表格 -->
    <el-table v-loading="loading" :data="productList" @selection-change="handleSelectionChange" style="width: 100%">
      <!-- <el-table-column type="selection" width="55" align="center" /> -->
      <el-table-column label="产品ID" align="center" prop="productId" width="100" />
      <el-table-column label="产品名称" align="center" prop="productName" width="200" />
      <el-table-column label="产品价格" align="center" prop="productPrice" width="150" />
      <el-table-column label="产品库存" align="center" prop="productStock" width="150" />
      <el-table-column label="产品状态" align="center" prop="productStatus" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.productStatus === '0' ? 'success' : 'danger'">
            {{ scope.row.productStatus === '0' ? '正常' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <!-- <el-table-column label="创建时间" align="center" width="180">
        <template #default="scope">
          {{ scope.row.createTime | parseTime }}
        </template>
      </el-table-column>
      <el-table-column label="修改时间" align="center" width="180">
        <template #default="scope">
          {{ scope.row.updateTime | parseTime }}
        </template>
      </el-table-column> -->
      <!-- 操作列 -->
      <el-table-column label="操作" align="center" width="100">
        <template #default="scope">
          <el-button
            size="mini"
            type="primary"
            @click="handlePreview(scope.row)"
          >预览</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-show="total > 0"
      :total="total"
      :page-size="queryParams.pageSize"
      :current-page="queryParams.pageNum"
      @current-change="handleCurrentChange"
      @size-change="handleSizeChange"
      layout="total, sizes, prev, pager, next, jumper"
      style="margin-top: 20px; text-align: center;"
    />

    <!-- 预览、添加或修改产品对话框 -->
    <el-dialog :title="title" v-model="open" width="800px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-tabs type="border-card">
          <el-tab-pane label="基本信息">
            <el-form-item label="产品名称" prop="productName">
              <el-input v-model="form.productName" placeholder="请输入产品名称" :readonly="isPreview" />
            </el-form-item>
            <!-- <el-form-item label="产品价格" prop="productPrice">
              <el-input v-model="form.productPrice" placeholder="请输入产品价格" type="number" step="0.01" :readonly="isPreview" />
            </el-form-item>
            <el-form-item label="产品库存" prop="productStock">
              <el-input v-model="form.productStock" placeholder="请输入产品库存" type="number" :readonly="isPreview" />
            </el-form-item> -->
            <el-form-item label="产品状态" prop="productStatus">
              <el-select v-model="form.productStatus" placeholder="请选择产品状态" :disabled="isPreview">
                <el-option label="正常" :value="'0'" />
                <el-option label="下架" :value="'1'" />
              </el-select>
            </el-form-item>
            <el-form-item label="产品分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择产品分类" :disabled="isPreview">
                <el-option
                  v-for="category in categoryTree"
                  :key="category.categoryId"
                  :label="category.categoryName"
                  :value="category.categoryId"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="产品描述" prop="productDesc">
              <el-input v-model="form.productDesc" placeholder="请输入产品描述" type="textarea" :rows="4" :readonly="isPreview" />
            </el-form-item>
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" placeholder="请输入备注" :readonly="isPreview" />
            </el-form-item>
          </el-tab-pane>
          <el-tab-pane label="产品图片">
            <el-form-item label="主图片" prop="mainImage">
              <el-upload
                class="upload-demo"
                action="#"
                :disabled="isPreview"
                :limit="1"
                v-model:file-list="mainImageList"
              >
                <el-button type="primary">上传图片</el-button>
              </el-upload>
            </el-form-item>
            <el-form-item label="轮播图" prop="carouselImages">
              <el-upload
                class="upload-demo"
                action="#"
                :disabled="isPreview"
                :limit="5"
                v-model:file-list="carouselImagesList"
              >
                <el-button type="primary">上传图片</el-button>
              </el-upload>
            </el-form-item>
            <el-form-item label="展示图" prop="detailImages">
              <el-upload
                class="upload-demo"
                action="#"
                :disabled="isPreview"
                :limit="10"
                v-model:file-list="detailImagesList"
              >
                <el-button type="primary">上传图片</el-button>
              </el-upload>
            </el-form-item>
          </el-tab-pane>
          <el-tab-pane label="规格参数">
            <el-button type="primary" plain size="mini" @click="handleAddSpec(0)" :disabled="isPreview">添加规格参数</el-button>
            <el-table :data="specList.filter(item => item.type === 0)" style="margin-top: 10px;">
              <el-table-column label="规格名称" prop="specName" />
              <el-table-column label="规格值" prop="specValue" />
              <el-table-column label="操作" width="150">
                <template #default="scope">
                  <el-button size="mini" type="primary" @click="handleEditSpec(scope.row)" :disabled="isPreview">修改</el-button>
                  <el-button size="mini" type="danger" @click="handleDeleteSpec(scope.row.specId)" :disabled="isPreview">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="产品特点">
            <el-button type="primary" plain size="mini" @click="handleAddSpec(1)" :disabled="isPreview">添加产品特点</el-button>
            <el-table :data="specList.filter(item => item.type === 1)" style="margin-top: 10px;">
              <el-table-column label="产品特点" prop="specName" />
              <el-table-column label="产品特点描述" prop="specValue" />
              <el-table-column label="操作" width="150">
                <template #default="scope">
                  <el-button size="mini" type="primary" @click="handleEditSpec(scope.row)" :disabled="isPreview">修改</el-button>
                  <el-button size="mini" type="danger" @click="handleDeleteSpec(scope.row.specId)" :disabled="isPreview">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

        </el-tabs>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm" :disabled="isPreview">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 规格参数对话框 -->
    <el-dialog :title="specForm.specId ? '修改规格参数' : '添加规格参数'" v-model="specDialogVisible" width="500px">
      <el-form ref="specFormRef" :model="specForm" :rules="specRules" label-width="80px">
        <el-form-item label="规格名称" prop="specName">
          <el-input v-model="specForm.specName" placeholder="请输入规格名称" />
        </el-form-item>
        <el-form-item label="规格值" prop="specValue">
          <el-input v-model="specForm.specValue" placeholder="请输入规格值" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitSpecForm">确 定</el-button>
          <el-button @click="cancelSpec">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
// 导入api接口的资源
import { listProduct, getProduct, addProduct, updateProduct, delProduct } from "@/api/system/product";
import { treeCategory, listCategory } from "@/api/system/productCategory";
import { getSpecByProductId, addSpec, updateSpec, delSpec, delSpecByProductId } from "@/api/system/productSpec";
import { parseTime } from "@/utils/ruoyi";
import { ElMessage } from "element-plus";

export default {
  name: "Product",
  components: {
  },
  filters: {
    parseTime(time) {
      return parseTime(time);
    }
  },
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 产品表格数据
      productList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 是否为预览模式     默认非预览状态
      isPreview: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        productName: null,
        productStatus: null,
        categoryId: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        
      },
      // 分类树
      categoryTree: [],
      // 分类列表
      categoryList: [],
      // 规格参数列表
      specList: [],
      // 规格参数表单
      specForm: {
        specId: null,
        specName: '',
        specValue: ''
      },
      // 规格参数对话框
      specDialogVisible: false,
      // 规格参数表单校验
      specRules: {
       
      },
      // 图片列表
      mainImageList: [],
      carouselImagesList: [],
      detailImagesList: [],
      // 调试信息
      debugData: true
    };
  },
  created() {
    this.getList();
    this.getCategoryTree();
    this.getProductCategoryList();
  },
  methods: {
    /** 查询产品列表 */
    getList() {
      this.loading = true;
      console.log('查询参数:', this.queryParams);
      listProduct(this.queryParams).then(response => {
        console.log('产品列表数据:', response);
        console.log('数据类型:', typeof response);
        console.log('是否包含rows:', 'rows' in response);
        console.log('是否包含total:', 'total' in response);
        
        // 处理后端返回的数据
        if (response && 'rows' in response) {
          this.productList = response.rows || [];
          this.total = response.total || 0;
          console.log('处理后的数据:', this.productList);
          console.log('处理后的总条数:', this.total);
        } else {
          console.error('后端返回的数据结构不正确:', response);
          this.productList = [];
          this.total = 0;
        }
        
        this.loading = false;
      }).catch(error => {
        console.error('获取产品列表失败:', error);
        this.loading = false;
      });
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },

    
    /** 获取分类树 */
    getCategoryTree() {
      treeCategory().then(response => {
        this.categoryTree = response.data;
      });
    },
    /** 获取产品规格参数 */
    getProductSpecs(productId) {
      if (productId) {
        getSpecByProductId(productId).then(response => {
          this.specList = response.data;
        });
      } else {
        this.specList = [];
      }
    },
    /** 添加规格参数 */
    handleAddSpec(type) {
      this.specForm = {
        specId: null,
        specName: '',
        specValue: '',
        type: type
      };
      this.specDialogVisible = true;
    },
  


    /*///////////////////////////// 2026-03-25 ////////////////////////////////////////////////////////////////*/
    /** 新增的按钮操作 */

    /** 预览按钮操作 */
    handlePreview(row) {
      console.log('点击预览按钮，行数据:', row);
      this.previewForm = { ...row };
      // this.resetForm("form");
      const productId = row.productId || this.ids[0];
      console.log('产品ID:', productId);
      getProduct(productId).then(response => {
        console.log('获取产品详情成功:', response);
        this.form = response.data;
        this.getProductSpecs(productId);
        // 更新图片列表
        this.updateImageLists();
        this.open = true;
        this.title = "预览产品";
        this.isPreview = true;                 //预览状态
        console.log('对话框状态:', this.open);
      }).catch(error => {
        console.error('获取产品详情失败:', error);
        ElMessage.error('获取产品详情失败，请稍后重试');
      });
    },

    /** 更新图片列表 */
    updateImageLists() {
      console.log('form数据:', this.form);
      // 主图片
      if (this.form.mainImage) {
        this.mainImageList = [{ 
          name: 'mainImage.jpg', 
          url: this.form.mainImage 
        }];
      } else {
        this.mainImageList = [];
      }
      // 轮播图
      if (this.form.carouselImages) {
        this.carouselImagesList = this.form.carouselImages.split(',').map((url, index) => ({
          name: `carouselImage${index + 1}.jpg`,
          url: url
        }));
      } else {
        this.carouselImagesList = [];
      }
      // 展示图
      if (this.form.detailImages) {
        this.detailImagesList = this.form.detailImages.split(',').map((url, index) => ({
          name: `detailImage${index + 1}.jpg`,
          url: url
        }));
      } else {
        this.detailImagesList = [];
      }
      console.log('图片列表:', this.mainImageList, this.carouselImagesList, this.detailImagesList);
    },

    /** 主图片上传 */
    handleMainImageChange(file) {
      // 这里可以添加上传逻辑
      console.log('主图片上传:', file);
    },

    /** 轮播图上传 */
    handleCarouselImagesChange(file) {
      // 这里可以添加上传逻辑
      console.log('轮播图上传:', file);
    },

    /** 展示图上传 */
    handleDetailImagesChange(file) {
      // 这里可以添加上传逻辑
      console.log('展示图上传:', file);
    },
    
    /** 查询产品分类列表 */
    getProductCategoryList() {
      listCategory().then(response => {
        this.categoryList = response.rows;
      });
    },

    /** 分页大小改变 */
    handleSizeChange(size) {
      this.queryParams.pageSize = size;
      this.getList();
    },

    /** 当前页码改变 */
    handleCurrentChange(current) {
      this.queryParams.pageNum = current;
      this.getList();
    }

  }
};
</script>
