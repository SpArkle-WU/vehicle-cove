<template>
    <div class="app-container">
        <el-row :gutter="20" class="max-container">
            <!-- 左侧 -->
            <el-col :span="status == 0 ? 16 : 24">
                <!-- 左上 -->
                <el-row class="left-top">
                    <el-descriptions :column="2">
                        <el-descriptions-item label="客户名称">{{ statementInfo.customerName }}</el-descriptions-item>
                        <el-descriptions-item label="联系方式">{{ statementInfo.customerPhone }}</el-descriptions-item>
                        <el-descriptions-item label="车牌号码">{{ statementInfo.licensePlate }}</el-descriptions-item>
                        <el-descriptions-item label="汽车类型">{{ statementInfo.carSeries }}</el-descriptions-item>
                        <el-descriptions-item label="服务类型">{{ serviceTypeLabel }}</el-descriptions-item>
                        <el-descriptions-item label="到店时间">{{ statementInfo.actualArrivalTime }}</el-descriptions-item>
                        <el-descriptions-item label="总消费金额">{{ totalAmountFromList }}</el-descriptions-item>
                        <el-descriptions-item label="实付价格">{{ payAmount }}</el-descriptions-item>
                        <el-descriptions-item label="优惠价格">
                            <!-- 未支付时显示输入框 -->
                            <el-input v-if="status == 0" class="statementInput" v-model="statementInfo.discountAmount"
                                @input="validateDiscountAmount" placeholder="请输入优惠金额" />
                            <!-- 已支付时显示文本 -->
                            <span v-else>{{ statementInfo.discountAmount || '0.00' }}</span>
                        </el-descriptions-item>
                    </el-descriptions>
                </el-row>
                <!-- 左下 -->
                <el-row class="left-bottom">
                    <!-- 左下按钮 -->
                    <el-row :gutter="10" class="mb8" v-if="status == 0">
                        <el-col :span="1.5">
                            <el-button type="primary" plain icon="el-icon-plus" size="mini"
                                @click="handleInsert">保存</el-button>
                        </el-col>
                        <el-col :span="1.5">
                            <el-button type="warning" plain icon="el-icon-money" size="mini"
                                @click="handlePay">支付</el-button>
                        </el-col>
                    </el-row>
                    <!-- 表格数据 -->
                    <el-table v-loading="statementItemLoading" :data="statementItemList" max-height="400">
                        <el-table-column label="服务名称" align="center" prop="itemName" />
                        <el-table-column label="服务价格" align="center" prop="itemPrice" />
                        <el-table-column label="服务数量" align="center" prop="itemQuantity" />
                        <el-table-column label="操作" align="center" class-name="small-padding fixed-width"
                            v-if="status == 0">
                            <template slot-scope="scope" v-if="status == 0">
                                <el-button size="small" icon="el-icon-plus" type="primary"
                                    @click="handleItemAdd(scope.row)"></el-button>
                                <el-button size="small" icon="el-icon-minus" type="danger"
                                    @click="handleItemMinus(scope.row)"></el-button>
                            </template>
                        </el-table-column>
                    </el-table>
                    <div class="page">
                        显示第 1 到第 {{ statementItemList.length }} 条记录，总共
                        {{ statementItemList.length }} 条记录
                    </div>
                </el-row>
            </el-col>
            <!-- 右侧 -->
            <el-col :span="8" v-if="status == 0">
                <!-- 右上 服务项高级搜索 -->
                <el-row class="right-top">
                    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="68px">
                        <el-form-item label="服务名称" prop="name">
                            <el-input v-model="queryParams.name" placeholder="请输入服务名称" clearable
                                @keyup.enter.native="handleQuery" />
                        </el-form-item>
                        <el-form-item label="是否套餐" prop="carPackage">
                            <el-select v-model="queryParams.carPackage" placeholder="请选择是否套餐" clearable>
                                <el-option v-for="dict in dict.type.item_serv_package" :key="dict.value"
                                    :label="dict.label" :value="dict.value" />
                            </el-select>
                        </el-form-item>
                        <el-form-item label="服务分类" prop="serviceCatalog">
                            <el-select v-model="queryParams.serviceCatalog" placeholder="请选择服务分类" clearable>
                                <el-option v-for="dict in dict.type.item_serv_type" :key="dict.value"
                                    :label="dict.label" :value="dict.value" />
                            </el-select>
                        </el-form-item>
                        <el-form-item label=" ">
                            <el-button round type="success" icon="el-icon-search" size="mini"
                                @click="handleQuery">搜索</el-button>
                        </el-form-item>
                    </el-form>
                </el-row>
                <!-- 右下 已上架服务项数据 -->
                <el-row class="right-bottom">
                    <!-- 表格数据 -->
                    <el-table v-loading="serviceItemLoading" :data="serviceItemList" max-height="400">
                        <el-table-column label="服务名称" align="center" prop="name" />
                        <el-table-column label="服务价格" align="center" prop="discountPrice" />
                        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
                            <template slot-scope="scope">
                                <el-button size="small" icon="el-icon-plus" type="primary"
                                    @click="handleAddServiceItem(scope.row)"></el-button>
                            </template>
                        </el-table-column>
                    </el-table>
                    <div class="page">
                        显示第 1 到第 {{ serviceItemList.length }} 条记录，总共
                        {{ serviceItemList.length }} 条记录
                    </div>
                </el-row>
            </el-col>
        </el-row>
    </div>
</template>

<script>
import { listStatementServiceItem } from "@/api/business/serviceItem"
import { getStatement } from "@/api/business/statement"
import { getStatementItemList, addStatementItem, payStatementItem } from "@/api/business/statementItem"

export default {
    name: 'statementItem',
    dicts: ['item_serv_package', 'item_serv_type'],
    data() {
        return {
            // 结算单id
            statementId: this.$route.params && this.$route.params.id,
            // 结算单详情信息 空对象 -- 用于数据回显
            statementInfo: {},
            // 结算状态
            status: 0,
            // 遮罩层
            statementItemLoading: false,
            // 结算单明细列表 空数组
            statementItemList: [],
            // 已上架服务项遮罩层
            serviceItemLoading: false,
            // 已上架服务项列表 
            serviceItemList: [],
            // 服务项高级查询数据
            queryParams: {
                name: undefined,
                carPackage: undefined,
                serviceCatalog: undefined,
                saleStatus: 1,   // 就要已上架的服务项
            }
        }
    },
    /*初始化页面 */
    created() {
        this.initData()
    },

    /**计算属性 */
    computed: {
        // 实时计算结算单明细总金额（根据选择的服务项动态计算）
        totalAmountFromList() {
            let total = 0

            this.statementItemList.forEach(item => {
                const price = parseFloat(item.itemPrice) || 0
                const quantity = parseInt(item.itemQuantity) || 0
                total += price * quantity
            })

            return total.toFixed(2)
        },
        // 实付价格（总金额 - 优惠金额）
        payAmount() {
            const total = parseFloat(this.totalAmountFromList) || 0
            const discount = parseFloat(this.statementInfo.discountAmount) || 0
            return (total - discount).toFixed(2)
        },
        // 服务类型标签,从int类型转换成字符串
        serviceTypeLabel() {
            return this.statementInfo.serviceType === 0 ? '维修' : '保养'
        }
    },
    methods: {
        /** 初始化数据 */
        initData() {
            this.getStatementInfo();
            this.getServiceItemList();
            this.getStatementItemData();
        },

        /** 获取结算单详情 */
        getStatementInfo() {
            if (this.statementId) {
                getStatement(this.statementId).then(response => {
                    this.statementInfo = response.data
                    this.status = response.data.status
                })
            }
        },
        // 加载已上架服务项
        getServiceItemList() {
            this.serviceItemLoading = true
            this.queryParams.params = {}
            listStatementServiceItem(this.queryParams).then(response => {
                this.serviceItemList = response.data;
                this.serviceItemLoading = false
            }).catch(() => {
                this.serviceItemLoading = false
            })
        },
        /** 搜索按钮操作 */
        handleQuery() {
            this.getServiceItemList()
        },

        /** 从右侧已上架服务项添加到结算单列表 */
        handleAddServiceItem(row) {
            const existingIndex = this.statementItemList.findIndex(item => item.itemId === row.id)
            if (existingIndex >= 0) {
                this.statementItemList[existingIndex].itemQuantity++
            } else {
                const newItem = {
                    statementId: this.statementId,
                    itemId: row.id,
                    itemName: row.name,
                    itemPrice: row.discountPrice,
                    itemQuantity: 1
                }
                this.statementItemList.push(newItem)
            }
        },

        /** 结算单明细数量 +1 */
        handleItemAdd(row) {
            row.itemQuantity++
        },

        /** 结算单明细数量 -1，数量为1时移除 */
        handleItemMinus(row) {
            if (row.itemQuantity > 1) {
                row.itemQuantity--
            } else {
                const index = this.statementItemList.findIndex(item => item.itemId === row.itemId)
                if (index >= 0) {
                    this.statementItemList.splice(index, 1)
                }
            }
        },

        /** 折扣价实时验证和格式化 - 不自动设为0 */
        validateDiscountAmount(val) {
            // 如果值不存在，设为空字符串
            if (val === undefined || val === null || val === '') {
                this.statementInfo.discountAmount = ''
                return
            }

            // 1. 只允许数字和小数点
            let cleanVal = String(val).replace(/[^\d.]/g, '')

            // 2. 只保留第一个小数点
            const dotIndex = cleanVal.indexOf('.')
            if (dotIndex !== -1) {
                cleanVal = cleanVal.slice(0, dotIndex + 1) + cleanVal.slice(dotIndex + 1).replace(/\./g, '')
            }

            // 3. 限制最多2位小数
            if (dotIndex !== -1 && cleanVal.length - dotIndex - 1 > 2) {
                cleanVal = cleanVal.slice(0, dotIndex + 3)
            }

            // 4. 如果是空字符串或只有小数点，保持为空
            if (cleanVal === '' || cleanVal === '.') {
                this.statementInfo.discountAmount = ''
                return
            }

            // 5. 不能超过总金额
            const total = parseFloat(this.totalAmountFromList) || 0
            const num = Number(cleanVal)
            if (!Number.isNaN(num) && num > total && total > 0) {
                cleanVal = total.toFixed(2)
                this.$modal.msgError('优惠金额不能大于总消费金额，已自动设为原价')
            }

            // 6. 更新数据
            this.statementInfo.discountAmount = cleanVal
        },

        /** 保存按钮 */
        handleInsert() {
            if (this.statementItemList.length === 0) {
                this.$modal.msgError('请先添加服务项')
                return
            }

            this.$modal.confirm('您确认保存当前明细项吗？').then(() => {
                const payload = {
                    statementId: this.statementId,
                    discountAmount: this.statementInfo.discountAmount || 0,
                    items: this.statementItemList.map(item => ({
                        itemId: item.itemId,
                        itemName: item.itemName,
                        itemPrice: item.itemPrice,
                        itemQuantity: item.itemQuantity
                    }))
                }
                addStatementItem(payload).then(() => {
                    this.getStatementInfo()
                    this.$modal.msgSuccess("保存明细项成功")
                })
            })
        },
        /** 获取已保存的结算单明细 */
        getStatementItemData() {
            if (this.statementId) {
                getStatementItemList(this.statementId).then(response => {
                    this.statementItemList = response.data || []
                })
            }
        },
        /** 支付按钮 */
        handlePay() {
            if (this.statementItemList.length === 0) {
                this.$modal.msgError("请先添加服务项")
                return
            }

            // 验证优惠金额是否合法
            const discount = parseFloat(this.statementInfo.discountAmount) || 0
            const total = parseFloat(this.totalAmountFromList) || 0
            if (discount > total) {
                this.$modal.msgError("优惠金额不能大于总消费金额")
                return
            }
            if (discount < 0) {
                this.$modal.msgError("优惠金额不能为负数")
                return
            }

            this.$modal.confirm('是否确认支付？').then(() => {
                const payload = {
                    statementId: this.statementId,
                    discountAmount: discount,
                    items: this.statementItemList.map(item => ({
                        itemId: item.itemId,
                        itemName: item.itemName,
                        itemPrice: item.itemPrice,
                        itemQuantity: item.itemQuantity
                    }))
                }
                return payStatementItem(payload)
            }).then(() => {
                this.status = 1
                this.getStatementInfo()
                this.$modal.msgSuccess("支付成功!")
            }).catch(() => { })
        }
    }
}
</script>

<style scoped>
/* 最大的容器 行 */
.max-container {
    box-shadow: 0 2px 4px rgba(0, 0, 0, .12), 0 0 6px rgba(0, 0, 0, .04);
    padding: 2% 1%;
    color: #333;
    background-color: #fff;
}

/* 左上结算单部分 */
.left-top {
    box-shadow: 0 2px 4px rgba(0, 0, 0, .12), 0 0 6px rgba(0, 0, 0, .04);
    padding: 2% 5%;
    border-radius: 1%;
}

/* 左下结算单明细部分 */
.left-bottom {
    box-shadow: 0 2px 4px rgba(0, 0, 0, .12), 0 0 6px rgba(0, 0, 0, .04);
    padding: 3% 2%;
    border-radius: 1%;
    margin-top: 3%;
}

/* 右上服务项高级搜索部分 */
.right-top {
    box-shadow: 0 2px 4px rgba(0, 0, 0, .12), 0 0 6px rgba(0, 0, 0, .04);
    padding: 3% 5% 5%;
    border-radius: 2%;
}

/* 右下已上架服务项部分 */
.right-bottom {
    box-shadow: 0 2px 4px rgba(0, 0, 0, .12), 0 0 6px rgba(0, 0, 0, .04);
    padding: 3% 2%;
    border-radius: 1%;
    margin-top: 7%;
}

/* 假分页文字样式 */
.page {
    line-height: 34px;
    font-size: 13px;
    color: #676a6c;
}

.statementInput {
    width: 15vw;
}
</style>