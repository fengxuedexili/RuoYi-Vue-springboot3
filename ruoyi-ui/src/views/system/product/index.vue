<!-- http://localhost:5174/product/list 
 首页/产品中心/产品管理
-->
<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="产品名称" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入产品名称"
          clearable
          style="width: 200px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="产品状态" prop="productStatus">
        <el-select v-model="queryParams.productStatus" placeholder="请选择产品状态" clearable style="width: 200px">
          <el-option label="草稿" value="0" />
          <el-option label="待审核" value="1" />
          <el-option label="已发布" value="2" />
          <el-option label="已下架" value="3" />
        </el-select>
      </el-form-item>
      <!-- 产品分类分类 -->
      <el-form-item label="产品分类" prop="categoryId">
        <el-select v-model="queryParams.categoryId" placeholder="请选择产品分类" clearable style="width: 200px">
          <el-option v-for="item in categoryList" :key="item.categoryId" :label="item.categoryName" :value="item.categoryId" />
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:product:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:product:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:product:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:product:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

<!-- 产品列表表格 -->
    <el-table v-loading="loading" :data="productList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="产品ID" align="center" prop="productId" />
      <el-table-column label="产品名称" align="center" prop="productName" />
      <el-table-column label="副标题" align="center" prop="subtitle" show-overflow-tooltip />
      <el-table-column label="产品分类" align="center">
        <template slot-scope="scope">
          {{ categoryName(scope.row.categoryId) }}
        </template>
      </el-table-column>
      <el-table-column label="排序" align="center" prop="sortNo" />
      <el-table-column label="产品状态" align="center" prop="productStatus">
        <template slot-scope="scope">
          <el-tag :type="statusType(scope.row.productStatus)">
            {{ statusLabel(scope.row.productStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发布时间" align="center" width="160">
        <template slot-scope="scope">
          {{ parseTime(scope.row.publishTime) }}
        </template>
      </el-table-column>
      <el-table-column label="更新人" align="center" prop="updateBy" />
      <el-table-column label="修改时间" align="center" width="160">
        <template slot-scope="scope">
          {{ parseTime(scope.row.updateTime) }}
        </template>
      </el-table-column>
      <!-- 操作列 -->
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">

        <template slot-scope="scope">

          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handlePreview(scope.row)"
            v-hasPermi="['system:product:preview']"
          >预览</el-button>

          <el-button
            v-if="scope.row.productStatus === '0'"
            size="mini"
            type="text"
            icon="el-icon-s-promotion"
            @click="handleSubmitAudit(scope.row)"
            v-hasPermi="['system:product:submit']"
          >提交审核</el-button>

          <el-button
            v-if="scope.row.productStatus === '3'"
            size="mini"
            type="text"
            icon="el-icon-refresh-left"
            @click="handleReedit(scope.row)"
            v-hasPermi="['system:product:edit']"
          >重新编辑</el-button>

          <el-button
            v-if="scope.row.productStatus === '1'"
            size="mini"
            type="text"
            icon="el-icon-check"
            @click="handleApprove(scope.row)"
            v-hasPermi="['system:product:audit']"
          >审核通过</el-button>

          <el-button
            v-if="scope.row.productStatus === '1'"
            size="mini"
            type="text"
            icon="el-icon-close"
            @click="handleReject(scope.row)"
            v-hasPermi="['system:product:audit']"
          >驳回</el-button>

          <el-button
            v-if="scope.row.productStatus === '1'"
            size="mini"
            type="text"
            icon="el-icon-upload2"
            @click="handlePublish(scope.row)"
            v-hasPermi="['system:product:publish']"
          >发布</el-button>

          <el-button
            v-if="scope.row.productStatus === '2'"
            size="mini"
            type="text"
            icon="el-icon-download"
            @click="handleOffline(scope.row)"
            v-hasPermi="['system:product:publish']"
          >下架</el-button>

          <el-button
            size="mini"
            type="text"
            icon="el-icon-link"
            @click="handleFrontPreview(scope.row)"
            v-hasPermi="['system:product:preview']"
          >前台预览</el-button>

          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:product:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row.productId)"
            v-hasPermi="['system:product:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改产品对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="800px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-tabs type="border-card">
          <el-tab-pane label="基本信息">
            <el-form-item label="产品名称" prop="productName">
              <el-input v-model="form.productName" placeholder="请输入产品名称" :readonly="isPreview" />
            </el-form-item>
            <el-form-item label="副标题" prop="subtitle">
              <el-input v-model="form.subtitle" placeholder="请输入副标题" :readonly="isPreview" />
            </el-form-item>
            <el-form-item label="排序号" prop="sortNo">
              <el-input-number v-model="form.sortNo" :min="0" :disabled="isPreview" />
            </el-form-item>
            <!-- <el-form-item label="产品价格" prop="productPrice">
              <el-input v-model="form.productPrice" placeholder="请输入产品价格" type="number" step="0.01" :readonly="isPreview" />
            </el-form-item>
            <el-form-item label="产品库存" prop="productStock">
              <el-input v-model="form.productStock" placeholder="请输入产品库存" type="number" :readonly="isPreview" />
            </el-form-item> -->
            <el-form-item label="产品状态" prop="productStatus">
              <el-select v-model="form.productStatus" placeholder="请选择产品状态" :disabled="isPreview">
                <el-option label="草稿" value="0" />
                <el-option label="待审核" value="1" />
                <el-option label="已发布" value="2" />
                <el-option label="已下架" value="3" />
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
            <el-collapse v-model="seoPanel">
              <el-collapse-item title="SEO 设置" name="seo">
                <el-form-item label="SEO标题" prop="seoTitle">
                  <el-input v-model="form.seoTitle" placeholder="请输入SEO标题" :readonly="isPreview" />
                </el-form-item>
                <el-form-item label="SEO关键词" prop="seoKeywords">
                  <el-input v-model="form.seoKeywords" placeholder="多个关键词用英文逗号分隔" :readonly="isPreview" />
                </el-form-item>
                <el-form-item label="SEO描述" prop="seoDescription">
                  <el-input v-model="form.seoDescription" type="textarea" :rows="3" placeholder="请输入SEO描述" :readonly="isPreview" />
                </el-form-item>
              </el-collapse-item>
            </el-collapse>
          </el-tab-pane>
          <el-tab-pane label="产品图片">
            <el-form-item label="主图片" prop="mainImage">
              <image-upload v-model="form.mainImage" :limit="1" :disabled="isPreview" />
            </el-form-item>
            <el-form-item label="轮播图" prop="carouselImages">
              <image-upload v-model="form.carouselImages" :limit="5" :disabled="isPreview" />
            </el-form-item>
            <el-form-item label="展示图" prop="detailImages">
              <image-upload v-model="form.detailImages" :limit="10" :disabled="isPreview" />
            </el-form-item>
          </el-tab-pane>
          <el-tab-pane label="规格参数">
            <el-button type="primary" plain size="mini" @click="handleAddSpec(0)" :disabled="isPreview">添加规格参数</el-button>
            <el-table :data="specList.filter(item => item.type === 0)" style="margin-top: 10px;">
              <el-table-column label="规格名称" prop="specName" />
              <el-table-column label="规格值" prop="specValue" />
              <el-table-column label="操作" width="150">
                <template slot-scope="scope">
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
                <template slot-scope="scope">
                  <el-button size="mini" type="primary" @click="handleEditSpec(scope.row)" :disabled="isPreview">修改</el-button>
                  <el-button size="mini" type="danger" @click="handleDeleteSpec(scope.row.specId)" :disabled="isPreview">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

        </el-tabs>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" :disabled="isPreview">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 规格参数对话框 -->
    <el-dialog :title="specForm.specId ? '修改规格参数' : '添加规格参数'" :visible.sync="specDialogVisible" width="500px">
      <el-form ref="specFormRef" :model="specForm" :rules="specRules" label-width="80px">
        <el-form-item label="规格名称" prop="specName">
          <el-input v-model="specForm.specName" placeholder="请输入规格名称" />
        </el-form-item>
        <el-form-item label="规格值" prop="specValue">
          <el-input v-model="specForm.specValue" placeholder="请输入规格值" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitSpecForm">确 定</el-button>
        <el-button @click="cancelSpec">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
// 导入api接口的资源
import { listProduct, getProduct, addProduct, updateProduct, delProduct, submitProduct, approveProduct, rejectProduct, publishProduct, offlineProduct, reeditProduct } from "@/api/system/product";
import { treeCategory, listCategory } from "@/api/system/productCategory";
import { getSpecByProductId, addSpec, updateSpec, delSpec, delSpecByProductId } from "@/api/system/productSpec";
import { parseTime } from "@/utils/ruoyi";

export default {
  name: "Product",
  components: {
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
        productName: [
          { required: true, message: "产品名称不能为空", trigger: "blur" }
        ],
        // productPrice: [
        //   { required: true, message: "产品价格不能为空", trigger: "blur" }
        // ],
        // productStock: [
        //   { required: true, message: "产品库存不能为空", trigger: "blur" }
        // ],
        productStatus: [
          { required: true, message: "产品状态不能为空", trigger: "blur" }
        ],
        categoryId: [
          { required: true, message: "产品分类不能为空", trigger: "blur" }
        ]
      },
      // 分类树
      categoryTree: [],
      // 分类列表
      categoryList: [],
      // SEO 折叠面板
      seoPanel: [],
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
        specName: [
          { required: true, message: '规格名称不能为空', trigger: 'blur' }
        ],
        specValue: [
          { required: true, message: '规格值不能为空', trigger: 'blur' }
        ]
      }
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
      listProduct(this.queryParams).then(response => {
        this.productList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    /** 内容状态标签类型 */
    statusType(status) {
      return { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }[status] || 'info';
    },
    /** 内容状态名称 */
    statusLabel(status) {
      return { 0: '草稿', 1: '待审核', 2: '已发布', 3: '已下架' }[status] || '未知';
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.productId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.resetForm("form");
      this.specList = [];
      this.open = true;
      this.title = "添加产品";
      this.isPreview = false;         //非预览状态
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.resetForm("form");
      const productId = row.productId || this.ids[0];
      getProduct(productId).then(response => {
        this.form = response.data;
        this.getProductSpecs(productId);
        this.open = true;
        this.title = "修改产品";
        this.isPreview = false;           //非预览状态
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.productId != null) {
            updateProduct(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addProduct(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              // 保存产品成功后，获取产品ID并保存规格参数
              const productId = response.data.productId;
              if (this.specList.length > 0) {
                // 批量保存规格参数
                const specPromises = this.specList.map(spec => {
                  return addSpec({ ...spec, productId });
                });
                Promise.all(specPromises).then(() => {
                  this.$modal.msgSuccess("规格参数保存成功");
                  this.open = false;
                  // 规格参数保存成功后，重新获取产品列表
                  this.getList();
                });
              } else {
                this.open = false;
                // 没有规格参数，直接重新获取产品列表
                this.getList();
              }
            });
          }
        }
      });
    },
    /** 取消按钮 */
    cancel() {
      this.open = false;
      this.resetForm("form");
      this.isPreview = false;                 //非预览状态
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const productIds = row.productId ? [row.productId] : this.ids;
      this.$modal.confirm('是否确认删除产品编号为"' + productIds + '"的数据项？').then(function() {
        return delProduct(productIds);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {});
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download("/system/product/export", { ...this.queryParams }, `product_${new Date().getTime()}.xlsx`);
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
    /** 编辑规格参数 */
    handleEditSpec(row) {
      this.specForm = { ...row };
      this.specDialogVisible = true;
    },
    /** 删除规格参数 */
    handleDeleteSpec(specId) {
      this.$modal.confirm('是否确认删除该规格参数？').then(() => {
        delSpec(specId).then(() => {
          this.getProductSpecs(this.form.productId);
          this.$modal.msgSuccess('删除成功');
        });
      });
    },
    /** 提交规格参数表单 */
    submitSpecForm() {
      this.$refs['specFormRef'].validate(valid => {
        if (valid) {
          if (this.form.productId) {
            const specData = { ...this.specForm, productId: this.form.productId };
            if (specData.specId) {
              updateSpec(specData).then(() => {
                this.specDialogVisible = false;
                this.getProductSpecs(this.form.productId);
                this.$modal.msgSuccess('修改成功');
              });
            } else {
              addSpec(specData).then(() => {
                this.specDialogVisible = false;
                this.getProductSpecs(this.form.productId);
                this.$modal.msgSuccess('新增成功');
              });
            }
          } else {
            // 产品还未保存，将规格参数添加到临时列表
            this.specList.push({
              specId: null,
              specName: this.specForm.specName,
              specValue: this.specForm.specValue,
              type: this.specForm.type
            });
            this.specDialogVisible = false;
            this.$modal.msgSuccess('规格参数已添加，将在产品保存后自动保存');
          }
        }
      });
    },
    /** 取消规格参数操作 */
    cancelSpec() {
      this.specDialogVisible = false;
      this.specForm = {
        specId: null,
        specName: '',
        specValue: '',
        type: 0
      };
    },


    /*///////////////////////////// 2026-03-25 ////////////////////////////////////////////////////////////////*/
    /** 新增的按钮操作 */

    /** 预览按钮操作 */
    handlePreview(row) {
      this.previewForm = { ...row };
      // this.resetForm("form");
      const productId = row.productId || this.ids[0];
      getProduct(productId).then(response => {
        this.form = response.data;
        this.getProductSpecs(productId);
        this.open = true;
        this.title = "预览产品";
        this.isPreview = true;                 //预览状态
      });
    },
    
    /** 查询产品分类列表 */
    getProductCategoryList() {
      listCategory({ pageNum: 1, pageSize: 100 }).then(response => {
        this.categoryList = response.rows;
      });
    },
    /** 分类名称 */
    categoryName(categoryId) {
      const item = this.categoryList.find(c => c.categoryId === categoryId);
      return item ? item.categoryName : '';
    },
    /** 提交审核 */
    handleSubmitAudit(row) {
      this.$modal.confirm('是否确认提交审核产品"' + row.productName + '"？').then(() => {
        return submitProduct(row.productId);
      }).then(() => {
        this.$modal.msgSuccess("提交成功");
        this.getList();
      }).catch(() => {});
    },
    /** 审核通过 */
    handleApprove(row) {
      this.$modal.confirm('是否确认审核通过产品"' + row.productName + '"？').then(() => {
        return approveProduct(row.productId);
      }).then(() => {
        this.$modal.msgSuccess("审核通过");
        this.getList();
      }).catch(() => {});
    },
    /** 审核驳回 */
    handleReject(row) {
      this.$prompt('请输入驳回意见', '审核驳回', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputValidator: value => {
          if (!value || !value.trim()) {
            return '驳回意见不能为空';
          }
          return true;
        }
      }).then(({ value }) => {
        return rejectProduct({ productId: row.productId, auditRemark: value });
      }).then(() => {
        this.$modal.msgSuccess("已驳回");
        this.getList();
      }).catch(() => {});
    },
    /** 发布 */
    handlePublish(row) {
      this.$modal.confirm('是否确认发布产品"' + row.productName + '"？').then(() => {
        return publishProduct(row.productId);
      }).then(() => {
        this.$modal.msgSuccess("发布成功");
        this.getList();
      }).catch(() => {});
    },
    /** 下架 */
    handleOffline(row) {
      this.$modal.confirm('是否确认下架产品"' + row.productName + '"？').then(() => {
        return offlineProduct(row.productId);
      }).then(() => {
        this.$modal.msgSuccess("已下架");
        this.getList();
      }).catch(() => {});
    },
    /** 重新编辑（已下架 → 草稿） */
    handleReedit(row) {
      this.$modal.confirm('是否将产品"' + row.productName + '"转为草稿重新编辑？').then(() => {
        return reeditProduct(row.productId);
      }).then(() => {
        this.$modal.msgSuccess("已转为草稿");
        this.getList();
      }).catch(() => {});
    },
    /** 前台预览 */
    handleFrontPreview(row) {
      window.open('http://localhost/product/' + row.productId, '_blank');
    },


  }
};
</script>