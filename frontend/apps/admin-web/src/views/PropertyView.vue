<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createAdminProperty,
  createAdminResident,
  deleteAdminProperty,
  deleteAdminResident,
  fetchAdminProperties,
  fetchAdminResidents,
  type PropertyStatus,
  type PropertyUnit,
  type PropertyUnitPayload,
  type ResidentProfile,
  type ResidentProfilePayload,
  type ResidentType,
  updateAdminProperty,
  updateAdminResident,
} from '@smart-community/api-client'

const loading = ref(false)
const properties = ref<PropertyUnit[]>([])
const residents = ref<ResidentProfile[]>([])

const propertyDialogVisible = ref(false)
const residentDialogVisible = ref(false)
const propertySubmitting = ref(false)
const residentSubmitting = ref(false)
const editingPropertyId = ref<number | null>(null)
const editingResidentId = ref<number | null>(null)

const propertyStatusMap: Record<PropertyStatus, string> = {
  OCCUPIED: '已入住',
  RENTED: '出租中',
  VACANT: '空置',
}

const residentTypeMap: Record<ResidentType, string> = {
  OWNER: '业主',
  FAMILY: '家属',
  TENANT: '租客',
}

const propertyForm = reactive<PropertyUnitPayload>({
  propertyCode: '',
  buildingName: '',
  unitNo: '',
  roomNo: '',
  area: 0,
  ownerName: '',
  ownerPhone: '',
  status: 'VACANT',
})

const residentForm = reactive<ResidentProfilePayload>({
  propertyCode: '',
  residentName: '',
  phone: '',
  residentType: 'OWNER',
  moveInDate: '',
  moveOutDate: '',
  emergencyContact: '',
  emergencyPhone: '',
})

const occupiedCount = computed(() => properties.value.filter((item) => item.status === 'OCCUPIED').length)
const rentedCount = computed(() => properties.value.filter((item) => item.status === 'RENTED').length)

function resetPropertyForm() {
  editingPropertyId.value = null
  propertyForm.propertyCode = ''
  propertyForm.buildingName = ''
  propertyForm.unitNo = ''
  propertyForm.roomNo = ''
  propertyForm.area = 0
  propertyForm.ownerName = ''
  propertyForm.ownerPhone = ''
  propertyForm.status = 'VACANT'
}

function resetResidentForm() {
  editingResidentId.value = null
  residentForm.propertyCode = ''
  residentForm.residentName = ''
  residentForm.phone = ''
  residentForm.residentType = 'OWNER'
  residentForm.moveInDate = ''
  residentForm.moveOutDate = ''
  residentForm.emergencyContact = ''
  residentForm.emergencyPhone = ''
}

function toResidentPayload(): ResidentProfilePayload {
  return {
    propertyCode: residentForm.propertyCode,
    residentName: residentForm.residentName,
    phone: residentForm.phone || undefined,
    residentType: residentForm.residentType,
    moveInDate: residentForm.moveInDate || undefined,
    moveOutDate: residentForm.moveOutDate || undefined,
    emergencyContact: residentForm.emergencyContact || undefined,
    emergencyPhone: residentForm.emergencyPhone || undefined,
  }
}

async function loadData() {
  loading.value = true
  try {
    const [{ data: propertyData }, { data: residentData }] = await Promise.all([
      fetchAdminProperties(),
      fetchAdminResidents(),
    ])
    properties.value = propertyData.data
    residents.value = residentData.data
  } catch {
    ElMessage.error('房产或住户数据加载失败，请刷新后重试')
  } finally {
    loading.value = false
  }
}

function openCreateProperty() {
  resetPropertyForm()
  propertyDialogVisible.value = true
}

function openEditProperty(row: PropertyUnit) {
  editingPropertyId.value = row.id
  propertyForm.propertyCode = row.propertyCode
  propertyForm.buildingName = row.buildingName
  propertyForm.unitNo = row.unitNo
  propertyForm.roomNo = row.roomNo
  propertyForm.area = Number(row.area || 0)
  propertyForm.ownerName = row.ownerName
  propertyForm.ownerPhone = row.ownerPhone || ''
  propertyForm.status = row.status
  propertyDialogVisible.value = true
}

async function submitProperty() {
  propertySubmitting.value = true
  try {
    if (editingPropertyId.value) {
      await updateAdminProperty(editingPropertyId.value, propertyForm)
      ElMessage.success('房屋更新成功')
    } else {
      await createAdminProperty(propertyForm)
      ElMessage.success('房屋创建成功')
    }
    propertyDialogVisible.value = false
    resetPropertyForm()
    await loadData()
  } catch (error) {
    const message = (error as { response?: { data?: { message?: string } } }).response?.data?.message
    ElMessage.error(message || '房屋保存失败')
  } finally {
    propertySubmitting.value = false
  }
}

async function removeProperty(row: PropertyUnit) {
  try {
    await ElMessageBox.confirm(`确认删除房屋 ${row.propertyCode} 吗？`, '删除提示', { type: 'warning' })
    await deleteAdminProperty(row.id)
    ElMessage.success('房屋删除成功')
    await loadData()
  } catch (error) {
    if (error === 'cancel') return
    const message = (error as { response?: { data?: { message?: string } } }).response?.data?.message
    ElMessage.error(message || '房屋删除失败')
  }
}

function openCreateResident() {
  resetResidentForm()
  residentDialogVisible.value = true
}

function openEditResident(row: ResidentProfile) {
  editingResidentId.value = row.id
  residentForm.propertyCode = row.propertyCode
  residentForm.residentName = row.residentName
  residentForm.phone = row.phone || ''
  residentForm.residentType = row.residentType
  residentForm.moveInDate = row.moveInDate || ''
  residentForm.moveOutDate = row.moveOutDate || ''
  residentForm.emergencyContact = row.emergencyContact || ''
  residentForm.emergencyPhone = row.emergencyPhone || ''
  residentDialogVisible.value = true
}

async function submitResident() {
  residentSubmitting.value = true
  try {
    const payload = toResidentPayload()
    if (editingResidentId.value) {
      await updateAdminResident(editingResidentId.value, payload)
      ElMessage.success('住户更新成功')
    } else {
      await createAdminResident(payload)
      ElMessage.success('住户创建成功')
    }
    residentDialogVisible.value = false
    resetResidentForm()
    await loadData()
  } catch (error) {
    const message = (error as { response?: { data?: { message?: string } } }).response?.data?.message
    ElMessage.error(message || '住户保存失败')
  } finally {
    residentSubmitting.value = false
  }
}

async function removeResident(row: ResidentProfile) {
  try {
    await ElMessageBox.confirm(`确认删除住户 ${row.residentName} 吗？`, '删除提示', { type: 'warning' })
    await deleteAdminResident(row.id)
    ElMessage.success('住户删除成功')
    await loadData()
  } catch (error) {
    if (error === 'cancel') return
    const message = (error as { response?: { data?: { message?: string } } }).response?.data?.message
    ElMessage.error(message || '住户删除失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <section class="grid-cards">
    <article class="stat-card warm">
      <span>房屋总数</span>
      <strong>{{ properties.length }}</strong>
    </article>
    <article class="stat-card cool">
      <span>已入住</span>
      <strong>{{ occupiedCount }}</strong>
    </article>
    <article class="stat-card">
      <span>出租中</span>
      <strong>{{ rentedCount }}</strong>
    </article>
    <article class="stat-card">
      <span>住户档案</span>
      <strong>{{ residents.length }}</strong>
    </article>
  </section>

  <section class="grid-two">
    <article class="panel">
      <div class="panel-head">
        <div>
          <h3>房产档案</h3>
          <p class="panel-tip">按楼栋、单元、房号统一管理房屋与产权信息。</p>
        </div>
        <el-button type="primary" @click="openCreateProperty">新增房屋</el-button>
      </div>
      <el-table v-loading="loading" :data="properties">
        <el-table-column prop="propertyCode" label="房屋编码" min-width="130" />
        <el-table-column label="楼栋/房号" min-width="180">
          <template #default="{ row }">
            {{ row.buildingName }} / {{ row.unitNo }} / {{ row.roomNo }}
          </template>
        </el-table-column>
        <el-table-column prop="ownerName" label="业主" width="110" />
        <el-table-column prop="area" label="面积" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            {{ propertyStatusMap[row.status] ?? row.status }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEditProperty(row)">编辑</el-button>
            <el-button link type="danger" @click="removeProperty(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </article>

    <article class="panel">
      <div class="panel-head">
        <div>
          <h3>住户档案</h3>
          <p class="panel-tip">支持迁入、迁出和业主/家属/租客身份维护。</p>
        </div>
        <el-button type="primary" plain @click="openCreateResident">新增住户</el-button>
      </div>
      <el-table v-loading="loading" :data="residents">
        <el-table-column prop="residentName" label="姓名" width="110" />
        <el-table-column label="身份" width="90">
          <template #default="{ row }">
            {{ residentTypeMap[row.residentType] ?? row.residentType }}
          </template>
        </el-table-column>
        <el-table-column prop="propertyCode" label="关联房屋" min-width="120" />
        <el-table-column prop="phone" label="联系电话" min-width="120" />
        <el-table-column prop="moveInDate" label="入住日期" width="110" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEditResident(row)">编辑</el-button>
            <el-button link type="danger" @click="removeResident(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </article>
  </section>

  <el-dialog v-model="propertyDialogVisible" :title="editingPropertyId ? '编辑房屋' : '新增房屋'" width="560px">
    <el-form label-position="top">
      <el-form-item label="房屋编码">
        <el-input v-model="propertyForm.propertyCode" />
      </el-form-item>
      <div class="form-grid">
        <el-form-item label="楼栋">
          <el-input v-model="propertyForm.buildingName" />
        </el-form-item>
        <el-form-item label="单元">
          <el-input v-model="propertyForm.unitNo" />
        </el-form-item>
        <el-form-item label="房号">
          <el-input v-model="propertyForm.roomNo" />
        </el-form-item>
        <el-form-item label="面积">
          <el-input-number v-model="propertyForm.area" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </div>
      <div class="form-grid">
        <el-form-item label="业主姓名">
          <el-input v-model="propertyForm.ownerName" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="propertyForm.ownerPhone" />
        </el-form-item>
        <el-form-item label="房屋状态">
          <el-select v-model="propertyForm.status" style="width: 100%">
            <el-option label="已入住" value="OCCUPIED" />
            <el-option label="出租中" value="RENTED" />
            <el-option label="空置" value="VACANT" />
          </el-select>
        </el-form-item>
      </div>
    </el-form>
    <template #footer>
      <el-button @click="propertyDialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="propertySubmitting" @click="submitProperty">保存</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="residentDialogVisible" :title="editingResidentId ? '编辑住户' : '新增住户'" width="560px">
    <el-form label-position="top">
      <div class="form-grid">
        <el-form-item label="关联房屋">
          <el-input v-model="residentForm.propertyCode" />
        </el-form-item>
        <el-form-item label="住户姓名">
          <el-input v-model="residentForm.residentName" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="residentForm.phone" />
        </el-form-item>
        <el-form-item label="住户类型">
          <el-select v-model="residentForm.residentType" style="width: 100%">
            <el-option label="业主" value="OWNER" />
            <el-option label="家属" value="FAMILY" />
            <el-option label="租客" value="TENANT" />
          </el-select>
        </el-form-item>
        <el-form-item label="入住日期">
          <el-input v-model="residentForm.moveInDate" type="date" />
        </el-form-item>
        <el-form-item label="迁出日期">
          <el-input v-model="residentForm.moveOutDate" type="date" />
        </el-form-item>
        <el-form-item label="紧急联系人">
          <el-input v-model="residentForm.emergencyContact" />
        </el-form-item>
        <el-form-item label="紧急联系电话">
          <el-input v-model="residentForm.emergencyPhone" />
        </el-form-item>
      </div>
    </el-form>
    <template #footer>
      <el-button @click="residentDialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="residentSubmitting" @click="submitResident">保存</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.panel-tip {
  margin: 4px 0 0;
  color: #5f6f82;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

@media (max-width: 1100px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
