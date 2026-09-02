<template>
  <div class="app-container">
    <!-- 高级搜索 -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option
            v-for="dict in dict.type.sick_leave_audit_status"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="请假日期">
        <el-date-picker
          v-model="daterangeDate"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        ></el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 按钮 -->
    <el-row :gutter="10" class="mb8">
    </el-row>

    <!-- 表格数据部分 -->
    <el-table v-loading="loading" :data="sickLeaveList">
      <el-table-column label="姓名" align="center" prop="userName" />
      <el-table-column label="工号" align="center" prop="userId" />
      <el-table-column label="开始日期" align="center" prop="startDate" />
      <el-table-column label="结束日期" align="center" prop="endDate" />
      <el-table-column label="天数" align="center" prop="days" />
      <el-table-column label="请假原因" align="center" prop="reason" />
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.sick_leave_audit_status" :value="scope.row.status"/>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-connection"
            @click="historyTaskHandle(scope.row)"
          >历史审批</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-set-up"
            @click="getProcessImgHandle(scope.row)"
          >进度查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- png图片查看对话框 -->
    <el-dialog :title="pngTitle" :visible.sync="pngOpen" width="800px" append-to-body>
      <img v-if="pngResource" :src="pngResource" style="width: 100%;" />
    </el-dialog>

    <!-- 审核历史对话框 -->
    <el-dialog :title="historyTaskTitle" :visible.sync="historyTaskOpen" width="800px" append-to-body>
      <el-table :data="historyTaskList">
        <el-table-column label="任务名称" align="center" prop="taskName" />
        <el-table-column label="开始时间" align="center" prop="startTime" />
        <el-table-column label="结束时间" align="center" prop="endTime" />
        <el-table-column label="总耗时" align="center" prop="durationInMillis" />
        <el-table-column label="审批意见" align="center" prop="comment" />
      </el-table>
      <div slot="footer" class="dialog-footer">
        <el-button @click="historyTaskCancelHandle">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { doneTaskList, getProcessImg, getHistoryTaskList } from "@/api/business/sickLeave"

export default {
  name: "SickLeaveDone",
  dicts: ['sick_leave_audit_status'],
  data() {
    return {
      // 审核历史数据
      historyTaskList: [],
      // 审核历史对话框标题
      historyTaskTitle: '',
      // 审核历史对话框弹出层是否显示
      historyTaskOpen: false,
      // png弹出层标题
      pngTitle: "",
      // png是否显示弹出层
      pngOpen: false,
      // png资源
      pngResource: '',
      // 遮罩层
      loading: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 病假单已办列表数据
      sickLeaveList: [],
      // 请假日期范围
      daterangeDate: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        userId: null,
        userName: null,
        status: null,
        searchBeginDate: null,
        searchEndDate: null,
      },
    }
  },
  created() {
    this.getList()
  },
  methods: {
    /** 查询已办任务列表 */
    getList() {
      this.loading = true
      // 设置请假日期范围
      if (this.daterangeDate && this.daterangeDate.length === 2) {
        this.queryParams.searchBeginDate = this.daterangeDate[0]
        this.queryParams.searchEndDate = this.daterangeDate[1]
      } else {
        this.queryParams.searchBeginDate = null
        this.queryParams.searchEndDate = null
      }
      doneTaskList(this.queryParams).then(response => {
        this.sickLeaveList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.daterangeDate = []
      this.resetForm("queryForm")
      this.handleQuery()
    },
    /** 流程图查看 */
    getProcessImgHandle(row) {
      if (!row.instanceId) {
        this.$modal.msgError("该病假单无流程实例");
        return;
      }
      getProcessImg(row.instanceId).then(resp => {
        this.pngResource = URL.createObjectURL(resp);
        this.pngTitle = '进度查看';
        this.pngOpen = true;
      })
    },
    /** 打开审核历史对话框 */
    historyTaskHandle(row) {
      if (!row.instanceId) {
        this.$modal.msgError("该病假单无流程实例");
        return;
      }
      getHistoryTaskList(row.instanceId).then(resp => {
        this.historyTaskList = resp.data;
        this.historyTaskTitle = '审批历史';
        this.historyTaskOpen = true;
      })
    },
    /** 关闭审核历史对话框 */
    historyTaskCancelHandle() {
      this.historyTaskOpen = false;
    }

  }
}
</script>
