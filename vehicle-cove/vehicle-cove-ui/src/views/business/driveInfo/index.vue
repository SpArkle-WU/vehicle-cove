<template>
  <div class="app-container">

    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="预约车型" prop="appointmentModel">
        <el-select v-model="queryParams.appointmentModel" placeholder="请选择预约车型" clearable>
          <el-option v-for="dict in dict.type.driver_status" :key="dict.value" :label="dict.label"
            :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="预约时间">
        <el-date-picker v-model="daterangeAppointmentDate" style="width: 240px" value-format="yyyy-MM-dd HH:mm:ss"
          type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
          v-hasPermi="['business:DriveInfo:add']">新增</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="DriveInfoList">
      <el-table-column label="客户名称" align="center" prop="customerName" />
      <el-table-column label="联系方式" align="center" prop="customerContact" />
      <el-table-column label="试驾车型" align="center" prop="appointmentModel">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.driver_status" :value="scope.row.appointmentModel" />
        </template>
      </el-table-column>
      <el-table-column label="预约时间" align="center" prop="appointmentDate" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.appointmentDate, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="试驾开始时间" align="center" prop="actualStartTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.actualStartTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="试驾结束时间" align="center" prop="actualEndTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.actualEndTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="试驾车牌" align="center" prop="licensePlate" />
      <el-table-column label="客户评分" align="center" prop="customerRating" />
      <el-table-column label="客户反馈" align="center" prop="customerFeedback" />

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <!-- 修改：已删除 / 已反馈 禁用 -->
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['business:DriveInfo:edit']"
            :disabled="scope.row.isDelete == 1 || scope.row.customerRating != null">修改</el-button>

          <!-- 反馈：已删除 / 已反馈 禁用，不能重复提交 -->
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdateOne(scope.row)"
            :disabled="scope.row.isDelete == 1 || scope.row.customerRating != null">用户反馈</el-button>

          <!-- 删除：已删除 禁用 / 已提交反馈(已试驾) 禁止删除 -->
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
            v-hasPermi="['business:DriveInfo:remove']"
            :disabled="scope.row.isDelete == 1 || scope.row.customerRating != null">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改试驾对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="24">
            <el-form-item label="客户名称" prop="customerName">
              <el-input v-model="form.customerName" placeholder="请输入客户名称" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="联系方式" prop="customerContact">
              <el-input v-model="form.customerContact" placeholder="请输入联系方式" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="试驾车型" prop="appointmentModel">
              <el-select v-model="form.appointmentModel" placeholder="请选择试驾车型">
                <el-option v-for="dict in dict.type.driver_status" :key="dict.value" :label="dict.label"
                  :value="parseInt(dict.value)"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="预约时间" prop="appointmentDate">
              <el-date-picker clearable v-model="form.appointmentDate" type="datetime"
                value-format="yyyy-MM-dd HH:mm:ss" placeholder="请选择预约时间">
              </el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 用户反馈对话框 -->
    <el-dialog title="试驾反馈" :visible.sync="openOne" width="500px" append-to-body>
      <el-form ref="formOne" :model="form" label-width="100px" :rules="rules">
        <el-row>
          <el-col :span="24">
            <el-form-item label="试驾车牌" prop="licensePlate">
              <el-input v-model="form.licensePlate" placeholder="请输入试驾车牌" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="开始时间" prop="actualStartTime">
              <el-date-picker clearable v-model="form.actualStartTime" type="datetime"
                value-format="yyyy-MM-dd HH:mm:ss" placeholder="选择开始时间">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="结束时间" prop="actualEndTime">
              <el-date-picker clearable v-model="form.actualEndTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss"
                placeholder="选择结束时间">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="用户评分" prop="customerRating">
              <!-- 只能输入数字，且限制 1~10 -->
              <el-input v-model.number="form.customerRating" type="number" placeholder="请输入用户评分（1-10）" min="1"
                max="10" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="用户反馈" prop="customerFeedback">
              <el-input type="textarea" v-model="form.customerFeedback" placeholder="请输入用户反馈" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitFeedback">确 定</el-button>
        <el-button @click="openOne = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listDriveInfo, getDriveInfo, delDriveInfo, addDriveInfo, updateDriveInfo, updateDriveInfoOne } from "@/api/business/driveInfo"

export default {
  name: "DriveInfo",
  dicts: ['driver_status'],
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      DriveInfoList: [],
      title: "",
      open: false,
      openOne: false,
      daterangeAppointmentDate: [],
      queryParams: {
        id: null,
        pageNum: 1,
        pageSize: 10,
        customerName: null,
        customerContact: null,
        appointmentModel: null,
        appointmentDate: null,
        createdAt: null,
        actualStartTime: null,
        actualEndTime: null,
        licensePlate: null,
        customerRating: null,
        customerFeedback: null,
      },
      form: {},
      // 评分 1~10 验证规则
      rules: {
        customerName: [
          { required: true, message: "客户名称不能为空", trigger: "blur" }
        ],
        customerContact: [
          { required: true, message: "联系方式不能为空", trigger: "blur" }
        ],
        appointmentModel: [
          { required: true, message: "试驾车型不能为空", trigger: "change" }
        ],
        appointmentDate: [
          { required: true, message: "预约时间不能为空", trigger: "change" }
        ],
        licensePlate: [
          { required: true, message: "车牌号不能为空", trigger: "blur" }
        ],
        actualStartTime: [
          { required: true, message: "开始时间不能为空", trigger: "change" }
        ],
        actualEndTime: [
          { required: true, message: "结束时间不能为空", trigger: "change" }
        ],
        customerRating: [
          { required: true, message: "用户评分不能为空", trigger: "blur" },
          { type: 'number', min: 1, max: 10, message: '评分必须在 1 ~ 10 之间', trigger: 'blur' }
        ],
        customerFeedback: [
          { required: true, message: "用户反馈不能为空", trigger: "blur" }
        ],
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      this.queryParams.params = {}
      if (this.daterangeAppointmentDate && this.daterangeAppointmentDate.length > 0) {
        this.queryParams.params["beginAppointmentDate"] = this.daterangeAppointmentDate[0]
        this.queryParams.params["endAppointmentDate"] = this.daterangeAppointmentDate[1]
      }
      listDriveInfo(this.queryParams).then(response => {
        this.DriveInfoList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    cancel() {
      this.open = false
      this.reset()
    },
    reset() {
      this.form = {
        id: null,
        customerName: null,
        customerContact: null,
        appointmentModel: null,
        appointmentDate: null,
        createdAt: null,
        actualStartTime: null,
        actualEndTime: null,
        licensePlate: null,
        customerRating: null,
        customerFeedback: null,
        isDelete: 0,
      }
      this.$nextTick(() => {
        this.$refs["form"]?.clearValidate()
        this.$refs["formOne"]?.clearValidate()
      })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.daterangeAppointmentDate = []
      this.resetForm("queryForm")
      this.handleQuery()
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = "添加试驾"
    },
    handleUpdate(row) {
      this.reset()
      getDriveInfo(row.id).then(res => {
        this.form = res.data
        this.open = true
        this.title = "修改试驾"
      })
    },
    handleUpdateOne(row) {
      this.reset()
      getDriveInfo(row.id).then(res => {
        this.form = res.data
        this.openOne = true
      })
    },
    // 提交新增/修改
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateDriveInfo(this.form).then(() => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addDriveInfo(this.form).then(() => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    // 提交反馈，标记已试驾已反馈
    submitFeedback() {
      this.$refs["formOne"].validate(valid => {
        if (valid) {
          updateDriveInfoOne(this.form).then(() => {
            this.$modal.msgSuccess("反馈成功")
            this.openOne = false
            this.getList()
          })
        }
      })
    },
    // 软删除
    handleDelete(row) {
      this.$modal.confirm('是否确认删除该试驾信息？').then(() => {
        return delDriveInfo(row.id)
      }).then(() => {
        this.$modal.msgSuccess("删除成功")
        this.getList()
      })
    }
  }
}
</script>