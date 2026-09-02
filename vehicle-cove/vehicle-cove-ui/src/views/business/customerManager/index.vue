<template>
    <div class="app-container">
        <!-- 搜索区域 -->
        <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch"
            label-width="80px">
            <el-form-item label="客户姓名" prop="customerName">
                <el-input v-model="queryParams.customerName" placeholder="请输入客户姓名" clearable
                    @keyup.enter.native="handleQuery" />
            </el-form-item>
            <el-form-item label="联系电话" prop="phone">
                <el-input v-model="queryParams.phone" placeholder="请输入联系电话" clearable
                    @keyup.enter.native="handleQuery" />
            </el-form-item>
            <el-form-item label="客户状态" prop="status">
                <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
                    <el-option v-for="dict in dict.type.customer_status" :key="dict.value" :label="dict.label"
                        :value="dict.value" />
                </el-select>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
                <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
            </el-form-item>
        </el-form>

        <!-- 按钮区域 -->
        <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
                <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
                    v-hasPermi="['business:customerManager:add']">新增</el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple"
                    @click="handleDelete" v-hasPermi="['business:customerManager:remove']">删除</el-button>
            </el-col>
        </el-row>

        <!-- 数据表格 -->
        <el-table v-loading="loading" :data="customerList" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="客户姓名" align="center" prop="customerName" />
            <el-table-column label="联系电话" align="center" prop="phone" />
            <el-table-column label="性别" align="center" prop="gender">
                <template slot-scope="scope">
                    <dict-tag :options="dict.type.sys_user_sex" :value="scope.row.gender" />
                </template>
            </el-table-column>
            <el-table-column label="客户来源" align="center" prop="source">
                <template slot-scope="scope">
                    <dict-tag :options="dict.type.customer_source" :value="scope.row.source" />
                </template>
            </el-table-column>
            <el-table-column label="销售人员" align="center" prop="salesmanName">
                <template slot-scope="scope">
                    <el-tag v-if="!scope.row.salesmanId" type="danger" size="small">未分配</el-tag>
                    <span v-else>{{ scope.row.salesmanName }}</span>
                </template>
            </el-table-column>
            <el-table-column label="客户状态" align="center" prop="status">
                <template slot-scope="scope">
                    <dict-tag :options="dict.type.customer_status" :value="scope.row.status" />
                </template>
            </el-table-column>
            <el-table-column label="创建时间" align="center" prop="createTime" width="160" />
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="300">
                <template slot-scope="scope">
                    <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
                        v-hasPermi="['business:customerManager:edit']" :disabled="scope.row.status == '3'">修改</el-button>
                    <el-button size="mini" type="text" icon="el-icon-user" @click="handleAssign(scope.row)"
                        v-hasPermi="['business:customerManager:assign']" :disabled="scope.row.status == '3'">
                        {{ scope.row.salesmanId ? '调整销售' : '分配销售' }}
                    </el-button>
                    <el-dropdown size="mini" @command="(command) => handleCommand(command, scope.row)">
                        <el-button size="mini" type="text" icon="el-icon-d-arrow-right">更多</el-button>
                        <el-dropdown-menu slot="dropdown">
                            <el-dropdown-item command="arrive" icon="el-icon-house"
                                :disabled="scope.row.status != '0' || !scope.row.salesmanId">到店</el-dropdown-item>
                            <el-dropdown-item command="serving" icon="el-icon-s-operation"
                                :disabled="scope.row.status != '1'">开始服务</el-dropdown-item>
                            <el-dropdown-item command="completed" icon="el-icon-circle-check"
                                :disabled="scope.row.status != '2' || scope.row.payStatus != 1">服务完成</el-dropdown-item>
                            <el-dropdown-item command="handleDelete" icon="el-icon-delete"
                                :disabled="scope.row.status != '0'"
                                v-hasPermi="['business:customerManager:remove']">删除</el-dropdown-item>
                        </el-dropdown-menu>
                    </el-dropdown>
                </template>
            </el-table-column>
        </el-table>

        <!-- 分页 -->
        <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum"
            :limit.sync="queryParams.pageSize" />

        <!-- 新增/修改弹窗 -->
        <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
            <el-form ref="form" :model="form" :rules="rules" label-width="100px">
                <el-form-item label="客户姓名" prop="customerName">
                    <el-input v-model="form.customerName" placeholder="请输入客户姓名" />
                </el-form-item>
                <el-form-item label="联系电话" prop="phone">
                    <el-input v-model="form.phone" placeholder="请输入联系电话" />
                </el-form-item>
                <el-form-item label="性别" prop="gender">
                    <el-select v-model="form.gender" placeholder="请选择性别">
                        <el-option v-for="dict in dict.type.sys_user_sex" :key="dict.value" :label="dict.label"
                            :value="dict.value" />
                    </el-select>
                </el-form-item>
                <el-form-item label="客户来源" prop="source">
                    <el-select v-model="form.source" placeholder="请选择客户来源">
                        <el-option v-for="dict in dict.type.customer_source" :key="dict.value" :label="dict.label"
                            :value="dict.value" />
                    </el-select>
                </el-form-item>
                <el-form-item label="销售人员" prop="salesmanId">
                    <el-select v-model="form.salesmanId" placeholder="请选择销售人员" filterable
                        :empty-text="salesmanList.length === 0 ? '暂无销售人员' : '无匹配数据'">
                        <el-option v-for="item in salesmanList" :key="item.userId" :label="item.nickName"
                            :value="item.userId" />
                    </el-select>
                </el-form-item>
                <el-form-item label="备注" prop="remark">
                    <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
                </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button type="primary" @click="submitForm">确 定</el-button>
                <el-button @click="cancel">取 消</el-button>
            </div>
        </el-dialog>

        <!-- 调整销售人员弹窗 -->
        <el-dialog title="调整销售人员" :visible.sync="assignOpen" width="400px" append-to-body>
            <el-form ref="assignForm" :model="assignForm" label-width="100px">
                <el-form-item label="客户姓名">
                    <el-input v-model="assignForm.customerName" disabled />
                </el-form-item>
                <el-form-item label="新销售人员">
                    <el-select v-model="assignForm.salesmanId" placeholder="请选择销售人员" filterable
                        :empty-text="salesmanList.length === 0 ? '暂无销售人员' : '无匹配数据'">
                        <el-option v-for="item in salesmanList" :key="item.userId" :label="item.nickName"
                            :value="item.userId" />
                    </el-select>
                </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button type="primary" @click="submitAssign">确 定</el-button>
                <el-button @click="assignOpen = false">取 消</el-button>
            </div>
        </el-dialog>
    </div>
</template>

<script>
import { listCustomer, getCustomer, addCustomer, updateCustomer, delCustomer, assignSalesman, updateCustomerStatus, listSalesman } from "@/api/business/customerManager";

export default {
    name: "CustomerManager",
    dicts: ['customer_status', 'customer_source', 'sys_user_sex'],
    data() {
        return {
            loading: false,
            ids: [],
            single: true,
            multiple: true,
            canBatchDelete: true,  // 批量删除是否可用
            showSearch: true,
            total: 0,
            customerList: [],
            title: "",
            open: false,
            assignOpen: false,
            salesmanList: [],
            form: {},
            assignForm: {},
            queryParams: {
                pageNum: 1,
                pageSize: 10,
                customerName: null,
                phone: null,
                status: null,
                source: null
            },
            rules: {
                customerName: [
                    { required: true, message: "客户姓名不能为空", trigger: "blur" }
                ],
                phone: [
                    { required: true, message: "联系电话不能为空", trigger: "blur" },
                    { pattern: /^1[3-9]\d{9}$/, message: "请输入正确的手机号", trigger: "blur" }
                ],
                salesmanId: [
                    { required: true, message: "请选择销售人员", trigger: "change" }
                ]
            }
        };
    },
    activated() {
        console.log('activated 执行 - 从缓存中激活')
        this.getList() // 重新查询数据
    },
    created() {
        this.getList();
        this.loadSalesmanList();
    },
    methods: {
        getList() {
            this.loading = true;
            listCustomer(this.queryParams).then(response => {
                this.customerList = response.rows;
                this.total = response.total;
                this.loading = false;
            });
        },
        loadSalesmanList() {
            listSalesman().then(res => {
                // 确保userId统一转为字符串，避免类型不匹配
                this.salesmanList = (res.data || []).map(item => ({
                    ...item,
                    userId: String(item.userId)
                }));
            });
        },
        handleQuery() {
            this.queryParams.pageNum = 1;
            this.getList();
        },
        resetQuery() {
            this.resetForm("queryForm");
            this.handleQuery();
        },
        handleSelectionChange(selection) {
            this.ids = selection.map(item => item.id);
            this.single = selection.length !== 1;
            this.multiple = !selection.length;
            // 批量删除：只有所有勾选记录都是"预约中"(status='0')才能删除
            this.canBatchDelete = selection.every(item => item.status === '0');
        },
        handleAdd() {
            this.reset();
            this.open = true;
            this.title = "新增客户";
        },
        handleUpdate(row) {
            this.reset();
            const id = row.id || this.ids[0];
            getCustomer(id).then(response => {
                this.form = response.data;
                if (this.form.salesmanId != null) {
                    this.form.salesmanId = String(this.form.salesmanId);
                }
                this.open = true;
                this.title = "修改客户";
            });
        },
        handleAssign(row) {
            this.assignForm = {
                customerId: row.id,
                customerName: row.customerName,
                salesmanId: row.salesmanId != null ? String(row.salesmanId) : null
            };
            this.assignOpen = true;
        },
        submitForm() {
            this.$refs["form"].validate(valid => {
                if (valid) {
                    // 提交前将salesmanId转为数字
                    const submitData = { ...this.form };
                    if (submitData.salesmanId != null) {
                        submitData.salesmanId = parseInt(submitData.salesmanId);
                    }
                    if (submitData.id != null) {
                        updateCustomer(submitData).then(response => {
                            this.$modal.msgSuccess("修改成功");
                            this.open = false;
                            this.getList();
                        });
                    } else {
                        addCustomer(submitData).then(response => {
                            this.$modal.msgSuccess("新增成功");
                            this.open = false;
                            this.getList();
                        });
                    }
                }
            });
        },
        submitAssign() {
            if (!this.assignForm.salesmanId) {
                this.$modal.msgError("请选择销售人员");
                return;
            }
            assignSalesman({
                customerId: this.assignForm.customerId,
                salesmanId: parseInt(this.assignForm.salesmanId)
            }).then(() => {
                this.$modal.msgSuccess("调整成功");
                this.assignOpen = false;
                this.getList();
            });
        },
        handleCommand(command, row) {
            switch (command) {
                case 'arrive':
                    this.updateStatus(row.id, '1');
                    break;
                case 'serving':
                    this.updateStatus(row.id, '2');
                    break;
                case 'completed':
                    this.updateStatus(row.id, '3');
                    break;
                case 'handleDelete':
                    this.handleDelete(row.id);
                    break;
            }
        },
        updateStatus(id, status) {
            this.$modal.confirm('确认更改客户状态？').then(() => {
                updateCustomerStatus(id, status).then(() => {
                    this.$modal.msgSuccess("状态更新成功");
                    this.getList();
                });
            }).catch(() => { });
        },
        handleDelete(id) {
            const ids = id || this.ids;
            this.$modal.confirm('是否确认删除选中的客户数据项？').then(() => {
                return delCustomer(ids);
            }).then(() => {
                this.getList();
                this.$modal.msgSuccess("删除成功");
            }).catch(() => { });
        },
        reset() {
            this.form = {
                id: null,
                customerName: null,
                phone: null,
                gender: "0",
                carSeries: null,
                source: "2",
                salesmanId: null,
                remark: null
            };
            this.resetForm("form");
        },
        cancel() {
            this.open = false;
            this.reset();
        }
    }
};
</script>