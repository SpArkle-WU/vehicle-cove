<template>
    <div class="app-container">
        <!-- 查询表单 -->
        <el-form :model="queryParams" ref="queryForm" size="small" inline>
            <el-form-item label="状态" prop="status">
                <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
                    <el-option v-for="dict in dict.type.sick_leave_audit_status" :key="dict.value" :label="dict.label"
                        :value="dict.value" />
                </el-select>
            </el-form-item>
            <el-form-item label="请假日期">
                <el-date-picker v-model="daterangeDate" style="width: 240px" value-format="yyyy-MM-dd" type="daterange"
                    range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
                <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
            </el-form-item>
        </el-form>

        <!-- 工具栏 -->
        <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
                <el-button type="primary" icon="el-icon-plus" @click="handleAdd">新增</el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="danger" icon="el-icon-delete" :disabled="deleteDisabled" @click="handleDelete">删除</el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="warning" icon="el-icon-edit" :disabled="editDisabled" @click="handleEdit">修改</el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="info" icon="el-icon-remove" :disabled="cancelDisabled"
                    @click="handleProcessCancel">撤销</el-button>
            </el-col>
        </el-row>

        <!-- 数据表格 -->
        <el-table :data="tableData" v-loading="loading" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="姓名" align="center" prop="userName" />
            <el-table-column label="工号" align="center" prop="userId" />
            <el-table-column label="开始日期" align="center" prop="startDate" />
            <el-table-column label="结束日期" align="center" prop="endDate" />
            <el-table-column label="天数" align="center" prop="days" />
            <el-table-column label="原因" align="center" prop="reason" />
            <el-table-column label="状态" align="center" prop="status">
                <template slot-scope="scope">
                    <dict-tag :options="dict.type.sick_leave_audit_status" :value="scope.row.status" />
                </template>
            </el-table-column>
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="280">
                <template slot-scope="scope">
                    <el-button :disabled="scope.row.status != 0" size="mini" type="text" icon="el-icon-upload"
                        @click="handleSubmitAudit(scope.row)">发起审核</el-button>
                    <el-button :disabled="!scope.row.instanceId" size="mini" type="text" icon="el-icon-set-up"
                        @click="getProcessImgHandle(scope.row)">进度查看</el-button>
                    <el-button :disabled="!scope.row.instanceId" size="mini" type="text" icon="el-icon-connection"
                        @click="historyTaskHandle(scope.row)">历史审批</el-button>
                </template>
            </el-table-column>
        </el-table>

        <!-- 分页 -->
        <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum"
            :limit.sync="queryParams.pageSize" />

        <!-- 新增/修改弹窗 -->
        <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
            <el-form :model="form" ref="form" :rules="rules" label-width="80px">
                <el-form-item label="申请人" required prop="userName">
                    <el-input v-model="form.userName" placeholder="请输入请假人姓名" />
                </el-form-item>
                <el-form-item label="工号" required prop="userId">
                    <el-input v-model="form.userId" placeholder="请输入工号" />
                </el-form-item>
                <el-form-item label="开始日期" required prop="startDate">
                    <el-date-picker v-model="form.startDate" type="date" value-format="yyyy-MM-dd" placeholder="选择开始日期"
                        style="width: 100%" />
                </el-form-item>
                <el-form-item label="结束日期" required prop="endDate">
                    <el-date-picker v-model="form.endDate" type="date" value-format="yyyy-MM-dd" placeholder="选择结束日期"
                        style="width: 100%" />
                </el-form-item>
                <el-form-item label="请假原因" required prop="reason">
                    <el-input v-model="form.reason" type="textarea" placeholder="请输入请假原因" />
                </el-form-item>
            </el-form>
            <div slot="footer">
                <el-button @click="open = false">取消</el-button>
                <el-button type="primary" @click="submitForm">确定</el-button>
            </div>
        </el-dialog>

        <!-- 发起审核弹窗：选择部门经理 -->
        <el-dialog :title="auditTitle" :visible.sync="auditOpen" width="500px" append-to-body>
            <el-form :model="auditForm" ref="auditForm" :rules="auditRules" label-width="100px">
                <el-form-item label="病假单编号" prop="sickLeaveId">
                    <el-input v-model="auditForm.sickLeaveId" disabled />
                </el-form-item>
                <el-form-item label="请假天数" prop="days">
                    <el-input v-model="auditForm.days" disabled />
                </el-form-item>
                <el-form-item label="部门经理" required prop="managerUserId">
                    <el-select v-model="auditForm.managerUserId" placeholder="请选择部门经理" filterable style="width:100%">
                        <el-option v-for="user in managerList" :key="user.userId" :label="user.nickName"
                            :value="user.userId" />
                    </el-select>
                </el-form-item>
            </el-form>
            <div slot="footer">
                <el-button @click="auditOpen = false">取消</el-button>
                <el-button type="primary" @click="submitAuditForm">确定</el-button>
            </div>
        </el-dialog>

        <!-- png图片查看对话框 -->
        <el-dialog :title="pngTitle" :visible.sync="pngOpen" width="800px" append-to-body>
            <div v-html="pngResource"></div>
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
                <el-button @click="historyTaskOpen = false">取 消</el-button>
            </div>
        </el-dialog>
    </div>
</template>

<script>
import { listSickLeave, getSickLeave, addSickLeave, updateSickLeave, deleteSickLeave, submitAudit, processCancel, getProcessImg, getHistoryTaskList } from "@/api/business/sickLeave";
import { listUserByRoleKey } from "@/api/system/user";

export default {
    name: "SickLeave",
    dicts: ['sick_leave_audit_status'],
    data() {
        return {
            // 遮罩层
            loading: false,
            // 弹出层
            open: false,
            title: "",
            // 表格数据
            tableData: [],
            // 总条数
            total: 0,
            // 选中的行
            selectedRows: [],
            // 是否单选（选中0个或大于1个时为true，禁用按钮）
            single: true,
            // 表单参数
            form: {},
            // 查询参数
            queryParams: {
                pageNum: 1,
                pageSize: 10,
                status: null,
                searchBeginDate: null,
                searchEndDate: null
            },
            // 请假日期范围
            daterangeDate: [],
            // 部门经理列表
            managerList: [],
            // 发起审核相关
            auditOpen: false,
            auditTitle: "发起审核",
            auditForm: {
                sickLeaveId: null,
                days: null,
                managerUserId: null
            },
            auditRules: {
                managerUserId: [
                    { required: true, message: "请选择部门经理", trigger: "change" }
                ]
            },
            // 流程图相关
            pngTitle: "",
            pngOpen: false,
            pngResource: '',
            // 审核历史相关
            historyTaskList: [],
            historyTaskTitle: "",
            historyTaskOpen: false,
            // 表单校验
            rules: {
                userName: [
                    { required: true, message: "申请人不能为空", trigger: "blur" }
                ],
                userId: [
                    { required: true, message: "工号不能为空", trigger: "blur" },
                    {
                        validator: (rule, value, callback) => {
                            if (value === null || value === undefined || value === '') {
                                callback();
                            } else if (!/^\d+$/.test(String(value))) {
                                callback(new Error("工号必须是数字"));
                            } else {
                                callback();
                            }
                        },
                        trigger: "blur"
                    }
                ],
                startDate: [
                    { required: true, message: "开始时间不能为空", trigger: "change" }
                ],
                endDate: [
                    { required: true, message: "结束时间不能为空", trigger: "change" }
                ],
                reason: [
                    { required: true, message: "请假理由不能为空", trigger: "blur" }
                ],
            }
        };
    },

    computed: {
        // 获取选中行的状态
        selectedStatus() {
            if (this.selectedRows.length === 1) {
                return this.selectedRows[0].status;
            }
            return null;
        },
        // 修改按钮禁用：仅"初始化"(0)可修改
        editDisabled() {
            return this.selectedRows.length !== 1 || this.selectedStatus !== 0;
        },
        // 删除按钮禁用：仅"初始化"(0)或"无需审核"(5)可删除
        deleteDisabled() {
            return this.selectedRows.length !== 1 || (this.selectedStatus !== 0 && this.selectedStatus !== 5);
        },
        // 撤销按钮禁用：仅"审核中"(1)可撤销
        cancelDisabled() {
            return this.selectedRows.length !== 1 || this.selectedStatus !== 1;
        }
    },

    created() {
        this.getList();
        this.loadManagerList();
    },

    methods: {
        handleQuery() {
            this.queryParams.pageNum = 1;
            this.getList();
        },

        resetQuery() {
            this.queryParams = {
                pageNum: 1,
                pageSize: 10,
                status: null,
                searchBeginDate: null,
                searchEndDate: null
            };
            this.daterangeDate = [];
            this.getList();
        },

        getList() {
            this.loading = true;

            if (this.daterangeDate && this.daterangeDate.length === 2) {
                this.queryParams.searchBeginDate = this.daterangeDate[0];
                this.queryParams.searchEndDate = this.daterangeDate[1];
            } else {
                this.queryParams.searchBeginDate = null;
                this.queryParams.searchEndDate = null;
            }

            listSickLeave(this.queryParams).then(res => {
                this.tableData = res.rows;
                this.total = res.total;
                this.loading = false;
            }).catch(err => {
                console.error('查询失败:', err);
                this.loading = false;
                this.$message.error('查询失败');
            });
        },

        loadManagerList() {
            listUserByRoleKey('manager').then(res => {
                this.managerList = res.data || [];
            });
        },

        /** 选择框变化 - 只有选中1条时才启用按钮 */
        handleSelectionChange(selection) {
            this.selectedRows = selection;
            this.single = selection.length !== 1;
        },

        handleAdd() {
            this.title = "新增病假单";
            this.form = {
                userName: '',
                userId: null,
                startDate: '',
                endDate: '',
                reason: ''
            };
            this.open = true;
        },

        /** 修改 - 仅当选中1条且状态为0(初始化)时可操作 */
        handleEdit() {
            if (this.selectedRows.length !== 1) {
                return;
            }
            const row = this.selectedRows[0];
            if (row.status !== 0) {
                this.$message.warning("仅状态为'初始化'的记录可修改");
                return;
            }
            this.title = "修改病假单";
            getSickLeave(row.id).then(res => {
                this.form = res.data;
                this.open = true;
            });
        },

        /** 删除 - 仅当选中1条且状态为0(初始化)或5(无需审核)时可操作 */
        handleDelete() {
            if (this.selectedRows.length !== 1) {
                return;
            }
            const row = this.selectedRows[0];
            if (row.status !== 0 && row.status !== 5) {
                this.$message.warning("仅状态为'初始化'或'无需审核'的记录可删除");
                return;
            }
            this.$confirm("确定删除该病假单？", "提示", { type: "warning" }).then(() => {
                deleteSickLeave(row.id).then(() => {
                    this.$message.success("删除成功");
                    this.getList();
                });
            });
        },

        /** 撤销 - 仅当选中1条且状态为1(审核中)时可操作 */
        handleProcessCancel() {
            if (this.selectedRows.length !== 1) {
                return;
            }
            const row = this.selectedRows[0];
            if (row.status !== 1) {
                this.$message.warning("仅状态为'审核中'的记录可撤销");
                return;
            }
            this.$modal.confirm("您是否要撤销当前流程？").then(() => {
                processCancel(row.id).then(() => {
                    this.getList();
                    this.$modal.msgSuccess("流程撤销成功");
                });
            });
        },

        /** 发起审核 */
        handleSubmitAudit(row) {
            this.auditForm = {
                sickLeaveId: row.id,
                days: row.days,
                managerUserId: null
            };
            this.auditOpen = true;
        },

        /** 提交审核 */
        submitAuditForm() {
            this.$refs.auditForm.validate(valid => {
                if (valid) {
                    submitAudit(this.auditForm.sickLeaveId, this.auditForm.managerUserId).then(() => {
                        this.$message.success("审核已发起");
                        this.auditOpen = false;
                        this.getList();
                    });
                }
            });
        },

        /** 流程图查看 */
        getProcessImgHandle(row) {
            if (!row.instanceId) {
                this.$modal.msgError("该病假单无流程实例");
                return;
            }
            getProcessImg(row.instanceId).then(resp => {
                this.pngResource = resp;
                this.pngTitle = '进度查看';
                this.pngOpen = true;
            });
        },

        /** 审核历史 */
        historyTaskHandle(row) {
            if (!row.instanceId) {
                this.$modal.msgError("该病假单无流程实例");
                return;
            }
            getHistoryTaskList(row.instanceId).then(resp => {
                this.historyTaskList = resp.data || [];
                this.historyTaskTitle = '审批历史';
                this.historyTaskOpen = true;
            }).catch(err => {
                console.error('获取审批历史失败:', err);
                this.$modal.msgError("获取审批历史失败");
            });
        },

        submitForm() {
            this.$refs.form.validate(valid => {
                if (valid) {
                    this.form.userId = Number(this.form.userId);

                    if (this.form.id) {
                        updateSickLeave(this.form).then(() => {
                            this.$message.success("修改成功");
                            this.open = false;
                            this.getList();
                        });
                    } else {
                        addSickLeave(this.form).then(() => {
                            this.$message.success("新增成功");
                            this.open = false;
                            this.getList();
                        });
                    }
                }
            });
        }
    },
};
</script>