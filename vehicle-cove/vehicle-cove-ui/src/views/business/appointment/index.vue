        <template>
            <div class="app-container">
                <!-- 高级搜索 -->
                <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch"
                    label-width="68px">
                    <el-form-item label="客户名称" prop="customerName">
                        <el-input v-model="queryParams.customerName" placeholder="请输入客户名称" clearable
                            @keyup.enter.native="handleQuery" />
                    </el-form-item>
                    <el-form-item label="联系方式" prop="customerPhone">
                        <el-input v-model="queryParams.customerPhone" placeholder="请输入联系方式" clearable
                            @keyup.enter.native="handleQuery" />
                    </el-form-item>
                    <el-form-item label="服务类型" prop="serviceType">
                        <el-select v-model="queryParams.serviceType" placeholder="请选择服务类型" clearable>
                            <el-option v-for="dict in dict.type.appoint_serv_type" :key="dict.value" :label="dict.label"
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
                </el-row>

                <!-- 表格 -->
                <el-table v-loading="loading" :data="appointmentList">
                    <el-table-column label="客户名称" align="center" prop="customerName" />
                    <el-table-column label="性别" align="center" prop="gender">
                        <template slot-scope="scope">
                            <dict-tag :options="dict.type.sys_user_sex" :value="scope.row.gender" />
                        </template>
                    </el-table-column>
                    <el-table-column label="联系方式" align="center" prop="customerPhone" />
                    <el-table-column label="预约时间" align="center" prop="appointmentTime" show-overflow-tooltip=""/>
                    <el-table-column label="到店时间" align="center" prop="actualArrivalTime" show-overflow-tooltip=""/>
                    <el-table-column label="车牌号码" align="center" prop="licensePlate" />
                    <el-table-column label="汽车类型" align="center" prop="carSeries" />
                    <el-table-column label="服务类型" align="center" prop="serviceType">
                        <template slot-scope="scope">
                            <dict-tag :options="dict.type.appoint_serv_type" :value="scope.row.serviceType" />
                        </template>
                    </el-table-column>
                    <el-table-column label="备注" align="center" prop="info" />
                    <el-table-column label="状态" align="center" prop="status">
                        <template slot-scope="scope">
                            <dict-tag :options="dict.type.appoint_serv_status" :value="scope.row.status" />
                        </template>
                    </el-table-column>
                    <el-table-column label="操作" align="center" class-name="small-padding fixed-width">

                        <template slot-scope="scope">
                            <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
                                :disabled="scope.row.status != 0">修改</el-button>

                            <el-button size="mini" type="text" icon="el-icon-house" @click="handleArrive(scope.row)"
                                :disabled="scope.row.status != 0 ">到店</el-button>

                            <el-button size="mini" type="text" icon="el-icon-tickets"
                                @click="handleBill(scope.row)" :disabled="scope.row.status == 0 || scope.row.status == 2 || scope.row.status == 3">结算单</el-button>

                            <el-dropdown size="mini" @command="(command) => handleCommand(command, scope.row)">
                                <el-button size="mini" type="text" icon="el-icon-d-arrow-right">更多</el-button>

                                <el-dropdown-menu slot="dropdown">
                                    <el-dropdown-item command="handleDelete" icon="el-icon-delete"
                                       :disabled="scope.row.status != 0"
                                >删除</el-dropdown-item>

                                <el-dropdown-item command=" handleCancel" icon="el-icon-remove"
                                        :disabled="scope.row.status != 0">取消</el-dropdown-item>
                                </el-dropdown-menu>
                            </el-dropdown>
                        </template>
                    </el-table-column>
                </el-table>

                <!-- 分页 -->
                <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum"
                    :limit.sync="queryParams.pageSize" @pagination="getList" />

                <!-- 添加或修改预约对话框 -->
                <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
                    <el-form ref="form" :model="form" :rules="rules" label-width="80px">
                        <el-form-item label="客户名称" prop="customerName">
                            <el-input v-model="form.customerName" placeholder="请输入客户名称" />
                        </el-form-item>
                        <el-form-item label="性别" prop="gender">
                            <el-select v-model="form.gender" placeholder="请选择性别">
                                <el-option v-for="dict in dict.type.sys_user_sex" :key="dict.value" :label="dict.label"
                                    :value="dict.value" />
                            </el-select>
                        </el-form-item>
                        <el-form-item label="联系方式" prop="customerPhone">
                            <el-input v-model="form.customerPhone" placeholder="请输联系方式" />
                        </el-form-item>
                        <el-form-item label="预约时间" prop="appointmentTime">
                            <el-date-picker v-model="form.appointmentTime" type="datetime" placeholder="选择预约时间"
                                value-format="yyyy-MM-dd HH:mm:ss" format="yyyy-MM-dd HH:mm:ss" />
                        </el-form-item>
                        <el-form-item label="车牌号码" prop="licensePlate">
                            <el-input v-model="form.licensePlate" placeholder="请输车牌号码" />
                        </el-form-item>
                        <el-form-item label="汽车类型" prop="carSeries">
                            <el-input v-model="form.carSeries" placeholder="请输汽车类型" />
                        </el-form-item>
                        <el-form-item label="服务类型" prop="serviceType">
                            <el-select v-model="form.serviceType" placeholder="请选择服务类型">
                                <el-option v-for="dict in dict.type.appoint_serv_type" :key="dict.value" :label="dict.label"
                                    :value="parseInt(dict.value)" />
                            </el-select>
                        </el-form-item>
                        <el-form-item label="备注" prop="info">
                            <el-input v-model="form.info" type="textarea" placeholder="请输入内容" />
                        </el-form-item>
                    </el-form>
                    <div slot="footer" class="dialog-footer">
                        <el-button type="primary" @click="submitForm">确 定</el-button>
                        <el-button @click="cancel">取 消</el-button>
                    </div>
                </el-dialog>
            </div>
        </template>

    <script>
    import { listAppointment, getAppointment, delAppointment, addAppointment, updateAppointment, cancelAppointment, arrival } from "@/api/business/appointment"
import { getOrCreateStatementByAppointment } from "@/api/business/statement"

    export default {
        name: "Appointment",
        dicts: ['appoint_serv_type', 'appoint_serv_status', 'sys_user_sex'],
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
                // 预约表格数据
                appointmentList: [],
                // 弹出层标题
                title: "",
                // 是否显示弹出层
                open: false,
                // 查询参数
                queryParams: {
                    pageNum: 1,
                    pageSize: 10,
                    customerName: undefined,
                    customerPhone: undefined,
                    serviceType: undefined
                },
                // 表单参数
                form: {},
                // 表单校验
                rules: {
                    customerName: [
                        { required: true, message: "客户名称不能为空", trigger: "blur" }
                    ],
                    gender: [
                        { required: true, message: "性别不能为空", trigger: "blur" }
                    ],
                    customerPhone: [
                        { required: true, message: "联系方式不能为空", trigger: "blur" }
                    ],
                    appointmentTime: [
                        { required: true, message: "预约时间不能为空", trigger: "change" }
                    ],
                    licensePlate: [
                        { required: true, message: "车牌号码不能为空", trigger: "blur" }
                    ],
                    carSeries: [
                        { required: true, message: "汽车类型不能为空", trigger: "blur" }
                    ],
                    serviceType: [
                        { required: true, message: "服务类型不能为空", trigger: "change" }
                    ],
                }
            }
        },
        // 添加这个方法
        activated() {
            console.log('activated 执行 - 从缓存中激活')
            this.getList() // 重新查询数据
        },
        created() {
            this.getList()
        },
        methods: {
            /** 查询预约列表 */
            getList() {
                this.loading = true
                listAppointment(this.queryParams).then(response => {
                    this.appointmentList = response.rows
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
                    id: undefined,
                    customerName: undefined,
                    customerPhone: undefined,
                    gender: undefined,
                    appointmentTime: undefined,
                    actualArrivalTime: undefined,
                    licensePlate: undefined,
                    carSeries: undefined,
                    serviceType: undefined,
                    info: undefined,
                    status: 0,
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
            /** 新增按钮操作 */
            handleAdd() {
                this.reset()
                this.open = true
                this.title = "添加预约"
            },
            /** 修改按钮操作 */
            handleUpdate(row) {
                this.reset()
                const id = row.id
                getAppointment(id).then(response => {
                    this.form = response.data
                    this.open = true
                    this.title = "修改预约"
                })
            },
            /** 提交按钮 */
            submitForm() {
                this.$refs["form"].validate(valid => {
                    if (valid) {
                        if (this.form.id != undefined) {
                            updateAppointment(this.form).then(() => {
                                this.$modal.msgSuccess("修改成功")
                                this.open = false
                                this.getList()
                            })
                        } else {
                            addAppointment(this.form).then(() => {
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
                this.$modal.confirm('是否确认删除预约编号为"' + id + '"的数据项？').then(function () {
                    return delAppointment(id)
                }).then(() => {
                    this.getList()
                    this.$modal.msgSuccess("删除成功")
                }).catch(() => { })
            },

            /**更多按钮 */
            handleCommand(command, row) {
                switch (command) {
                    case "handleDelete":
                        this.handleDelete(row)
                        break
                    case "handleCancel":
                        this.handleCancel(row)
                        break
                    default:
                        break
                }
            },

            /** 取消按钮操作 */
            handleCancel(row) {
                this.$modal.confirm('客户是否取消?').then(() => {
                    return cancelAppointment(row.id);
                }).then(() => {
                    this.getList();
                    this.$modal.msgSuccess("取消成功");
                }).catch(() => { });

            },

            /** 到店按钮操作 */
            handleArrive(row) {
                this.$modal.confirm('确定到店吗').then(() => {    // function()函数中,this指向当前函数,用=>,this指向当前VUE控件
                    return arrival(row.id);
                }).then(() => {
                    this.getList();
                    this.$modal.msgSuccess("到店成功");
                }).catch(() => { });
            },

            /** 结算单按钮操作 */
            handleBill(row) {
                const appointmentId = row.id
                getOrCreateStatementByAppointment(appointmentId).then(response => {
                    const statementId = response.data
                    this.getList()
                    this.$router.push("/business/statementItem/index/" + statementId)
                })
            }
        }
    }
    </script>
