<template>
  <div class="app-container">
     <!-- 高级搜索 -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option
            v-for="dict in dict.type.pck_audit_status"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
       <el-form-item label="创建时间">
        <el-date-picker
          v-model="daterangeCreateTime"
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
    <el-table v-loading="loading" :data="carPackageAuditList">
      <el-table-column label="套餐名称" align="center" prop="serviceItemName" />
      <el-table-column label="套餐价格" align="center" prop="serviceItemPrice" />
      <el-table-column label="套餐备注" align="center" prop="serviceItemInfo" />
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.pck_audit_status" :value="scope.row.status"/>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="info" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="auditOpenHandle(scope.row)"
          >审批</el-button>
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
      <div v-html="pngResource"></div>
    </el-dialog>
    
    <!-- 审核历史对话框 -->
    <el-dialog :title="historyTaskTitle" :visible.sync="historyTaskOpen" width="800px" append-to-body>
        <el-table  :data="historyTaskList">
          <el-table-column label="服务名称" align="center" prop="taskName" />
          <el-table-column label="开始时间" align="center" prop="startTime" />
          <el-table-column label="结束时间" align="center" prop="endTime" />
          <el-table-column label="总耗时" align="center" prop="durationInMillis" />
          <el-table-column label="审批意见" align="center" prop="comment" />
        </el-table>
        <div slot="footer" class="dialog-footer">
          <el-button @click="historyTaskCancelHandle">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 审批对话框 -->
    <el-dialog :title="auditTitle" :visible.sync="auditOpen" width="500px" append-to-body>
        <el-form :model="form" label-width="100px">
            <el-form-item label="审批意见" prop="auditStatus">
              <el-select v-model="form.auditStatus" placeholder="请选择审批意见"  style="width:50%">
                <el-option label="审核拒绝" value="1"></el-option>
                <el-option label="审核通过" value="2"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="批注信息" prop="info">
              <el-input type="textarea" v-model="form.info" placeholder="请输入批注信息" />
            </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="auditSubmit">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { todotaskList , getProcessImg ,processCancel ,getHistoryTaskList, audit} from "@/api/business/carPackageAudit"

export default {
  name: "CarPackageAudit",
  dicts: ['pck_audit_status'],
  data() {
    return {
      // 套餐审核 id
      id:'',
      // 审批数据
      form:{},
      // 审批对话框标题
      auditTitle:'',
      // 审批对话框显示隐藏
      auditOpen:false,
      // 审核历史数据
      historyTaskList:[],
      // 审核历史对话框标题
      historyTaskTitle:'',
      // 审核历史对话框弹出层是否显示
      historyTaskOpen:false,
      // png弹出层标题
      pngTitle: "",
      // png是否显示弹出层
      pngOpen: false,
      // png资源
      pngResource:'',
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
      // 审核列表表格数据
      carPackageAuditList: [],
      // 创建时间时间范围
      daterangeCreateTime: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        serviceItemId: null,
        serviceItemName: null,
        serviceItemInfo: null,
        serviceItemPrice: null,
        instanceId: null,
        creatorId: null,
        info: null,
        status: null,
      },
    }
  },
  created() {
    this.getList()
  },
  methods: {
    /** 查询审核列表列表 */
    getList() {
      this.loading = true
      this.queryParams.params = {}
      if (null != this.daterangeCreateTime && '' != this.daterangeCreateTime) {
        this.queryParams.params["beginCreateTime"] = this.daterangeCreateTime[0]
        this.queryParams.params["endCreateTime"] = this.daterangeCreateTime[1]
      }
      todotaskList(this.queryParams).then(response => {
        this.carPackageAuditList = response.rows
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
      this.daterangeCreateTime = []
      this.resetForm("queryForm")
      this.handleQuery()
    },
    /** 流程图查看 */
    getProcessImgHandle(row) {
      // 发送异步请求
      getProcessImg(row.instanceId).then(resp => {
        this.pngResource = resp;
        this.pngTitle = '进度查看' ;
        this.pngOpen = true;
      }) 
    },
    /** 流程撤销 */
    processCancelHandle(id){
      this.$modal.confirm("您是否要撤销当前流程？").then(()=>{
        processCancel(id).then(()=>{
          this.getList();
          this.$modal.msgSuccess("流程撤销成功");
        })
      })
    },
    /** 打开审核历史对话框 */
    historyTaskHandle(row){
      getHistoryTaskList(row.instanceId).then(resp => {
        this.historyTaskList = resp.data;
        this.historyTaskTitle = '审批历史';
        this.historyTaskOpen = true;
      })
    },
    /** 关闭审核历史对话框 */
    historyTaskCancelHandle(){
      this.historyTaskOpen = false;
    },
    // 表单重置
    reset() {
      this.form = {
        auditStatus:undefined,
        info:undefined
      }
      this.resetForm("form")
    },
    /** 打开审批对话框 */
    auditOpenHandle(row){
      this.reset();
      this.id = row.id; // 存 id
      this.auditTitle = '流程审核'
      this.auditOpen = true;
    },
    /** 关闭审批对话框 */
    cancel() {
      this.auditOpen = false
    },
    /**审批功能 */
    auditSubmit(){
      // 封装参数
      let data = {
        id:this.id,
        auditStatus:this.form.auditStatus,
        info:this.form.info,
      }
      // 发送异步请求，实现审批
      audit(data).then(()=>{
        this.getList();
        this.$modal.msgSuccess("审批成功");
        this.auditOpen = false;
      })
    }

  }
}
</script>
