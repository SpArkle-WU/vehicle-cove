<template>
  <div class="app-container">
    <!-- 高级搜索 -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="服务名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入服务项名称" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="是否套餐" prop="carPackage">
        <el-select v-model="queryParams.carPackage" placeholder="请选择是否套餐" clearable>
          <el-option v-for="dict in dict.type.item_serv_package" :key="dict.value" :label="dict.label"
            :value="dict.value" />
        </el-select>
      </el-form-item>

      <el-form-item label="服务分类" prop="serviceCatalog">
        <el-select v-model="queryParams.serviceCatalog" placeholder="请选择服务分类" clearable>
          <el-option v-for="dict in dict.type.item_serv_type" :key="dict.value" :label="dict.label"
            :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="审核状态" prop="auditStatus">
        <el-select v-model="queryParams.auditStatus" placeholder="请选择审核状态" clearable>
          <el-option v-for="dict in dict.type.item_serv_audit_status" :key="dict.value" :label="dict.label"
            :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="上架状态" prop="saleStatus">
        <el-select v-model="queryParams.saleStatus" placeholder="请选择上架状态" clearable>
          <el-option v-for="dict in dict.type.item_serv_up_status" :key="dict.value" :label="dict.label"
            :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 按钮 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-position" size="mini" @click="handleAudit"
          :disabled="!canAudit">发起审核</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <!-- 表格 -->
    <el-table v-loading="loading" :data="serviceItemList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="服务名称" align="center" prop="name" />
      <el-table-column label="服务原价" align="center" prop="originalPrice" />
      <el-table-column label="折扣价" align="center" prop="discountPrice" />
      <el-table-column label="是否套餐" align="center" prop="carPackage">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.item_serv_package" :value="scope.row.carPackage" />
        </template>
      </el-table-column>
      <el-table-column label="服务分类" align="center" prop="serviceCatalog">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.item_serv_type" :value="scope.row.serviceCatalog" />
        </template>
      </el-table-column>
      <el-table-column label="审核状态" align="center" prop="auditStatus">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.item_serv_audit_status" :value="scope.row.auditStatus" />
        </template>
      </el-table-column>
      <el-table-column label="上架状态" align="center" prop="saleStatus">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.item_serv_up_status" :value="scope.row.saleStatus" />
        </template>
      </el-table-column>
      <el-table-column label="备注信息" align="center" prop="info" show-overflow-tooltip="" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            :disabled="scope.row.saleStatus == 1 || (scope.row.saleStatus == 0 && scope.row.carPackage == 1 && scope.row.auditStatus == 1)">修改</el-button>

          <el-button size="mini" type="text" v-if="scope.row.saleStatus == 0" icon="el-icon-top-right"
            @click="handleOn(scope.row)"
            :disabled="scope.row.saleStatus == 1 || (scope.row.saleStatus == 0 && scope.row.carPackage == 1 && scope.row.auditStatus != 2)">上架</el-button>

          <el-button size="mini" type="text" v-else icon="el-icon-bottom-right" @click="handleOff(scope.row)"
            :disabled="scope.row.saleStatus == 0">下架</el-button>

          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
            :disabled="scope.row.saleStatus == 1 || (scope.row.saleStatus == 0 && scope.row.carPackage == 1 && scope.row.auditStatus == 1)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改服务项对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="24">
            <el-form-item label="服务项名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入服务项名称" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="服务项原价" prop="originalPrice">
              <el-input v-model="form.originalPrice" placeholder="请输入服务项原价" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="折扣价" prop="discountPrice">
              <el-input v-model="form.discountPrice" placeholder="请输入服务项折扣价" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="是否套餐" prop="carPackage">
              <el-radio-group v-model="form.carPackage">
                <el-radio v-for="dict in dict.type.item_serv_package" :key="dict.value" :label="parseInt(dict.value)">
                  {{ dict.label }}
                </el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="服务分类" prop="serviceCatalog">
              <el-select v-model="form.serviceCatalog" placeholder="请选择服务分类">
                <el-option v-for="dict in dict.type.item_serv_type" :key="dict.value" :label="dict.label"
                  :value="parseInt(dict.value)" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注信息" prop="info">
              <el-input v-model="form.info" placeholder="请输入备注信息" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 发起审核对话框 -->
    <el-dialog title="发起审核" :visible.sync="auditOpen" width="550px" append-to-body>
      <el-form ref="auditForm" :model="auditForm" label-width="100px">
        <el-form-item label="服务名称" prop="name">
          <el-input v-model="auditForm.name" disabled />
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input v-model="auditForm.originalPrice" disabled />
        </el-form-item>
        <el-form-item label="折扣价" prop="discountPrice">
          <el-input v-model="auditForm.discountPrice" disabled />
        </el-form-item>
        <el-form-item label="审核流程">
          <el-input value="服务套餐审核流程" disabled />
        </el-form-item>
        <el-form-item label="审核人(店长)">
          <el-select size="medium" v-model="auditForm.shopOwnerId" placeholder="请选择店长">
            <el-option v-for="(item) in shopOwners" :key="item.userId" :label="item.nickName" :value="item.userId">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="审核人(财务)" v-if="showFinanceAuditor">
          <el-select size="medium" v-model="auditForm.financeId" placeholder="请选择财务">
            <el-option v-for="(item) in finances" :key="item.userId" :label="item.nickName" :value="item.userId">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注信息" prop="info">
          <el-input v-model="auditForm.info" type="textarea" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="auditSubmitForm">确 定</el-button>
        <el-button @click="auditCancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listServiceItem, getServiceItem, delServiceItem, addServiceItem, updateServiceItem, saleOn, saleOff, getAuditInfo , submitAudit } from "@/api/business/serviceItem"

export default {
  name: "ServiceItem",
  dicts: ['item_serv_up_status', 'item_serv_audit_status', 'item_serv_type', 'item_serv_package'],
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
      // 服务项表格数据
      serviceItemList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 审核对话框
      auditOpen: false,
      // 当前选中的服务项ID
      selectedId: null,
      // ⭐简化审核表单，使用独立的数据结构
      auditForm: {
        id: null,
        name: '',
        originalPrice: 0,
        discountPrice: 0,
        shopOwnerId: null,
        financeId: null,
        info: ''
      },
      // 店长列表
      shopOwners: [],
      // 财务列表
      finances: [],
      // 是否显示财务审核人
      showFinanceAuditor: false,
      // 查询参数 -->列表页的 查询参数对象 ，包含的是搜索条件和分页信息
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        originalPrice: null,
        discountPrice: null,
        carPackage: null,
        info: null,
        serviceCatalog: null,
        auditStatus: null,
        saleStatus: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        name: [
          { required: true, message: "服务项名称不能为空", trigger: "blur" }
        ],
        originalPrice: [
          { required: true, message: "服务项原价不能为空", trigger: "blur" }
        ],
        discountPrice: [
          { required: true, message: "服务折扣价不能为空", trigger: "blur" }
        ],
        carPackage: [
          { required: true, message: "是否套餐不能为空", trigger: "change" }
        ],
        serviceCatalog: [
          { required: true, message: "服务项分类不能为空", trigger: "change" }
        ],
      }
    }
  },
  // 使用计算属性判断是否可以审核
  computed: {
    canAudit() {
      // 只有选中一个且满足条件才能审核
      if (this.ids.length !== 1) return false
      const row = this.serviceItemList.find(item => item.id === this.ids[0])
      if (!row) return false
      // 是否套餐、是否处于初始化状态、是否未上架
      return row.carPackage === 1 && row.auditStatus === 0 && row.saleStatus === 0
    }
  },
  activated() {
    console.log('activated 执行 - 从缓存中激活')
    this.getList() // 重新查询数据
  },
  created() {
    this.getList()
  },
  methods: {
    /** 查询服务项列表 */
    getList() {
      this.loading = true
      listServiceItem(this.queryParams).then(response => {
        this.serviceItemList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        name: null,
        originalPrice: null,
        discountPrice: null,
        carPackage: 0,
        info: null,
        createTime: null,
        serviceCatalog: null,
        auditStatus: null,
        saleStatus: null
      }
      this.resetForm("form")
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm")
      this.handleQuery()
    },
    /** 多选框选中数据 */
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
      // 保存选中的ID
      if (selection.length === 1) {
        this.selectedId = selection[0].id
      } else {
        this.selectedId = null
      }
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      this.open = true
      this.title = "添加服务项"
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id
      getServiceItem(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = "修改服务项"
        this.getList()
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateServiceItem(this.form).then(() => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addServiceItem(this.form).then(() => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const id = row.id
      this.$modal.confirm('是否确认删除服务项编号为"' + id + '"的数据项？').then(() => {
        return delServiceItem(id)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("删除成功")
      }).catch(() => { })
    },

    /** 上架按钮操作 */
    handleOn(row) {
      this.$modal.confirm('是否上架该服务项？').then(() => {
        return saleOn(row.id)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("上架成功")
      }).catch(() => { })
    },

    /** 下架按钮操作 */
    handleOff(row) {
      this.$modal.confirm('是否下架该服务项？').then(() => {
        return saleOff(row.id)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("下架成功")
      }).catch(() => { })
    },

    /** 5. 发起审核按钮操作 */
    handleAudit() {
      // 使用计算属性 canAudit 判断 校验：只能审核一个待审核的套餐服务
      if (!this.canAudit) {
        this.$modal.msgWarning("请选择一条待审核的套餐服务")
        return
      }
      // 获取选中的服务项id
      const id = this.ids[0] 
      // 调用API获取列表信息
      getAuditInfo(id).then(response => {
        const data = response.data
        // 根据后端返回结构填充表单
        this.auditForm = {
          // ?可操作符,即使为null不会报错，返回 undefined,避免空指针
          id: data.id || data.busServiceItem?.id,
          name: data.name || data.busServiceItem?.name,
          originalPrice: data.originalPrice || data.busServiceItem?.originalPrice,
          discountPrice: data.discountPrice || data.busServiceItem?.discountPrice,
          shopOwnerId: null,
          financeId: null,
          info: ''
        }
        // 绑定下拉框数据:店长和财务列表
        this.shopOwners = data.shopOwners || []
        this.finances = data.finances || []
        // 判断是否需要财务审核（折扣价达到某个阈值）
        this.showFinanceAuditor = this.finances.length > 0
        // 打开模态框
        this.auditOpen = true
      }).catch(() => {
        this.$modal.msgError("获取审核信息失败")
      })
    },

    /** 审核提交 */
    auditSubmitForm() {
      // 表单验证
      if (!this.auditForm.shopOwnerId) {
        this.$modal.msgWarning("请选择店长")
        return
      }
      if (this.showFinanceAuditor && !this.auditForm.financeId) {
        this.$modal.msgWarning("请选择财务")
        return
      }

      // 提交审核
      this.$modal.confirm('确认发起审核？').then(() => {
        // 1. 专门为 提交审核 封装的参数对象,字段名与后端匹配
        const params = {
          serviceItemId: this.auditForm.id,        // id → serviceItemId
          shopOwnerId: this.auditForm.shopOwnerId,
          financeId: this.auditForm.financeId,
          info: this.auditForm.info
        }
        // 2. 返回 Promise，等待请求完成
        return submitAudit(params)
      }).then(() => {
        // 3. 请求成功后才执行
        this.$modal.msgSuccess("审核发起成功")
        this.auditOpen = false
        this.getList()
      }).catch(() => { })
    },

    /** 审核取消 */
    auditCancel() {
      this.auditOpen = false
      this.auditForm = {
        id: null,
        name: '',
        originalPrice: 0,
        discountPrice: 0,
        shopOwnerId: null,
        financeId: null,
        info: ''
      }
    }
  }
}
</script>