import axios from 'axios'

export const API_BASE_URL = (import.meta as ImportMeta & { env?: { VITE_API_BASE_URL?: string } }).env?.VITE_API_BASE_URL
  ?? 'http://localhost:8080/api'

export const ADMIN_TOKEN_STORAGE_KEY = 'smart-community-admin-token'
export const STAFF_TOKEN_STORAGE_KEY = 'smart-community-staff-token'
export const AUTH_FAILURE_EVENT = 'smart-community-auth-failure'

let tokenStorageKey = ADMIN_TOKEN_STORAGE_KEY
let authFailureNotifying = false

export const http = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
})

function createBusinessError(response: {
  data?: {
    success?: boolean
    message?: string
  }
}) {
  const error = new Error(response.data?.message || '请求失败') as Error & {
    response: typeof response
    code?: string
  }
  error.response = response
  return error
}

export function setTokenStorageKey(key: string) {
  tokenStorageKey = key
}

export function getTokenStorageKey() {
  return tokenStorageKey
}

export function getStoredToken() {
  return localStorage.getItem(tokenStorageKey) ?? ''
}

export function saveStoredToken(token: string) {
  localStorage.setItem(tokenStorageKey, token)
}

export function clearStoredToken() {
  localStorage.removeItem(tokenStorageKey)
}

function emitAuthFailure(status: number, message: string) {
  if (authFailureNotifying || typeof window === 'undefined') {
    return
  }

  authFailureNotifying = true
  window.dispatchEvent(new CustomEvent(AUTH_FAILURE_EVENT, {
    detail: {
      status,
      message,
    },
  }))

  window.setTimeout(() => {
    authFailureNotifying = false
  }, 300)
}

http.interceptors.request.use((config) => {
  const token = getStoredToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const payload = response.data as { success?: boolean; message?: string } | undefined
    if (payload && payload.success === false) {
      return Promise.reject(createBusinessError(response))
    }
    return response
  },
  (error) => {
    const status = error?.response?.status as number | undefined
    const message = error?.response?.data?.message as string | undefined

    if (status === 401 || status === 403) {
      clearStoredToken()
      emitAuthFailure(
        status,
        message?.trim()
          ? message
          : status === 403
            ? '当前账号没有访问该页面的权限，请重新登录正确角色账号'
            : '登录状态已失效，请重新登录',
      )
    }

    return Promise.reject(error)
  },
)

export type ApiResponse<T> = {
  success: boolean
  message: string
  data: T
  timestamp: string
}

export type UserRole = 'ADMIN' | 'STAFF' | 'OWNER'
export type UserApprovalStatus = 'PENDING' | 'APPROVED' | 'REJECTED'
export type PropertyStatus = 'OCCUPIED' | 'VACANT' | 'RENTED'
export type ResidentType = 'OWNER' | 'FAMILY' | 'TENANT'
export type BillStatus = 'UNPAID' | 'OVERDUE' | 'PAID' | 'REFUNDED'
export type BillCategory = 'PROPERTY_FEE' | 'PARKING_FEE' | 'WATER_FEE' | 'ELECTRICITY_FEE'
export type WorkOrderStatus = 'CREATED' | 'ACCEPTED' | 'ASSIGNED' | 'PROCESSING' | 'COMPLETED' | 'CLOSED'
export type WorkOrderPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
export type WorkOrderType = 'REPAIR' | 'COMPLAINT' | 'SUGGESTION'
export type PaymentChannel = 'WECHAT' | 'ALIPAY'
export type PaymentStatus = 'CREATED' | 'SUCCESS' | 'REFUNDED' | 'FAILED'

export type CurrentUser = {
  id: number
  username: string
  displayName: string
  phone: string
  role: UserRole
  linkedPropertyCode?: string
  department?: string
}

export type LoginPayload = {
  username: string
  password: string
}

export type RegisterPayload = {
  username: string
  password: string
  displayName: string
  phone: string
  linkedPropertyCode?: string
  department?: string
}

export type RegistrationResult = {
  id: number
  username: string
  displayName: string
  role: UserRole
  approvalStatus: UserApprovalStatus
}

export type UserRegistrationSummary = {
  id: number
  username: string
  displayName: string
  phone: string
  role: UserRole
  enabled: boolean
  linkedPropertyCode?: string
  department?: string
  approvalStatus: UserApprovalStatus
  approvalRemark?: string
  reviewedBy?: string
  reviewedAt?: string
  createdAt?: string
}

export type ReviewUserRegistrationPayload = {
  remark?: string
}

export type PropertyUnit = {
  id: number
  propertyCode: string
  buildingName: string
  unitNo: string
  roomNo: string
  area: number
  ownerName: string
  ownerPhone?: string
  status: PropertyStatus
  createdAt?: string
  updatedAt?: string
}

export type PropertyUnitPayload = {
  propertyCode: string
  buildingName: string
  unitNo: string
  roomNo: string
  area: number
  ownerName: string
  ownerPhone?: string
  status: PropertyStatus
}

export type ResidentProfile = {
  id: number
  propertyCode: string
  residentName: string
  phone?: string
  residentType: ResidentType
  moveInDate?: string
  moveOutDate?: string
  emergencyContact?: string
  emergencyPhone?: string
  createdAt?: string
  updatedAt?: string
}

export type ResidentProfilePayload = {
  propertyCode: string
  residentName: string
  phone?: string
  residentType: ResidentType
  moveInDate?: string
  moveOutDate?: string
  emergencyContact?: string
  emergencyPhone?: string
}

export type ChargeItem = {
  id: number
  itemCode: string
  itemName: string
  category: BillCategory
  defaultAmount: number
  active: boolean
  targetPropertyStatus?: PropertyStatus
  description?: string
  createdAt?: string
  updatedAt?: string
}

export type ChargeItemPayload = {
  itemName: string
  category: BillCategory
  defaultAmount: number
  active: boolean
  targetPropertyStatus?: PropertyStatus
  description?: string
}

export type Bill = {
  id: number
  billNo: string
  propertyCode: string
  payerName: string
  category: BillCategory
  amount: number
  dueDate: string
  status: BillStatus
  paymentChannel?: PaymentChannel
  paidAt?: string
  createdAt?: string
  updatedAt?: string
}

export type BillGenerationResponse = {
  chargeItemName: string
  generatedCount: number
  generatedBills: Bill[]
}

export type PaymentRecord = {
  id: number
  paymentNo: string
  billNo: string
  propertyCode: string
  payerName: string
  category?: BillCategory
  amount: number
  channel: PaymentChannel
  status: PaymentStatus
  thirdTradeNo?: string
  createdAt?: string
  updatedAt?: string
}

export type PaymentOrder = {
  paymentNo: string
  channel: PaymentChannel
  amount: number
  payUrl: string
  qrCodeContent: string
  expireAt?: string
}

export type StaffOwnerInfo = {
  property: PropertyUnit
  residents: ResidentProfile[]
}

export type StaffBillingInfo = {
  property: PropertyUnit
  bills: Bill[]
  paymentRecords: PaymentRecord[]
  totalBillCount: number
  unpaidBillCount: number
  paidBillCount: number
  refundedBillCount: number
  totalBillAmount: number
  unpaidAmount: number
  paidAmount: number
  refundedAmount: number
}

export type Notice = {
  id: number
  title: string
  content: string
  publisherName: string
  publishAt?: string
  expireAt?: string
  pinned: boolean
  readCount: number
  targetRole: UserRole
  attachmentUrl?: string
  createdAt?: string
  updatedAt?: string
}

export type NoticeReadRecord = {
  id: number
  noticeId: number
  username: string
  userRole: UserRole
  readAt: string
  createdAt?: string
  updatedAt?: string
}

export type WorkOrder = {
  id: number
  orderNo: string
  propertyCode: string
  type: WorkOrderType
  title: string
  description: string
  reporterName: string
  assigneeName?: string
  contactPhone?: string
  attachments?: string
  status: WorkOrderStatus
  priority: WorkOrderPriority
  acceptedAt?: string
  completedAt?: string
  satisfactionScore?: number
  feedback?: string
  createdAt?: string
  updatedAt?: string
}

export type WorkOrderAttachment = {
  id?: number
  workOrderId: number
  fileName: string
  fileUrl: string
  uploaderName: string
  uploaderRole: UserRole
  createdAt?: string
  updatedAt?: string
}

export type WorkOrderLog = {
  id: number
  workOrderId: number
  action: string
  operatorName: string
  operatorRole: UserRole
  statusBefore?: WorkOrderStatus
  statusAfter?: WorkOrderStatus
  remark?: string
  createdAt?: string
  updatedAt?: string
}

export type WorkOrderDetail = {
  workOrder: WorkOrder
  attachments: WorkOrderAttachment[]
  logs: WorkOrderLog[]
}

export type InspectionTask = {
  id: number
  taskNo: string
  taskName: string
  deviceName: string
  location: string
  inspectorName: string
  status: string
  scheduledAt?: string
  completedAt?: string
  result?: string
}

export type DashboardOverview = {
  collectionRate: number
  paidAmount: number
  overdueAmount: number
  overdueBillCount: number
  pendingWorkOrderCount: number
  pendingAcceptanceWorkOrderCount: number
  satisfactionScore: number
  workOrderCompletionRate: number
  averageHandleHours: number
  billCategoryStats: Array<{ label: string; value: number }>
  workOrderTypeStats: Array<{ label: string; value: number }>
  noticeReadStats: Array<{ label: string; value: number }>
  staffPerformance: Array<{ assigneeName: string; totalOrders: number; completedOrders: number }>
  collectionTrend: Array<{ label: string; value: number }>
  satisfactionTrend: Array<{ label: string; value: number }>
}

export type OwnerHome = {
  property: PropertyUnit
  residents: ResidentProfile[]
  unpaidBillCount: number
  unpaidAmount: number
  pendingWorkOrderCount: number
  latestNotices: Notice[]
  notices: Notice[]
  recentWorkOrders: WorkOrder[]
}

export type CreateNoticePayload = {
  title: string
  content: string
  targetRole: UserRole
  expireAt: string
  pinned: boolean
  attachmentUrl?: string
}

export type CreateWorkOrderPayload = {
  type: WorkOrderType
  title: string
  description: string
  contactPhone: string
  priority: WorkOrderPriority
  attachments?: string[]
}

export type UpdateWorkOrderStatusPayload = {
  status: WorkOrderStatus
  assigneeName?: string
  feedback?: string
  attachments?: string[]
}

export type ReviewWorkOrderPayload = {
  satisfactionScore: number
  feedback?: string
}

export type GenerateBillsPayload = {
  chargeItemId: number
  dueDate: string
  amount?: number
  propertyCodes?: string[]
}

export type PayBillPayload = {
  channel: PaymentChannel
}

export async function login(payload: LoginPayload) {
  return http.post<ApiResponse<{ accessToken: string; user: CurrentUser }>>('/auth/login', payload)
}

export async function registerOwner(payload: RegisterPayload) {
  return http.post<ApiResponse<RegistrationResult>>('/auth/register/owner', payload)
}

export async function registerStaff(payload: RegisterPayload) {
  return http.post<ApiResponse<RegistrationResult>>('/auth/register/staff', payload)
}

export async function fetchCurrentUser() {
  return http.get<ApiResponse<CurrentUser>>('/auth/me')
}

export async function fetchAdminOverview() {
  return http.get<ApiResponse<DashboardOverview>>('/admin/dashboard/overview')
}

export async function fetchAdminUserRegistrations() {
  return http.get<ApiResponse<UserRegistrationSummary[]>>('/admin/user-registrations')
}

export async function approveAdminUserRegistration(id: number, payload: ReviewUserRegistrationPayload = {}) {
  return http.post<ApiResponse<UserRegistrationSummary>>(`/admin/user-registrations/${id}/approve`, payload)
}

export async function rejectAdminUserRegistration(id: number, payload: ReviewUserRegistrationPayload = {}) {
  return http.post<ApiResponse<UserRegistrationSummary>>(`/admin/user-registrations/${id}/reject`, payload)
}

export async function fetchAdminProperties() {
  return http.get<ApiResponse<PropertyUnit[]>>('/admin/properties')
}

export async function createAdminProperty(payload: PropertyUnitPayload) {
  return http.post<ApiResponse<PropertyUnit>>('/admin/properties', payload)
}

export async function updateAdminProperty(id: number, payload: PropertyUnitPayload) {
  return http.put<ApiResponse<PropertyUnit>>(`/admin/properties/${id}`, payload)
}

export async function deleteAdminProperty(id: number) {
  return http.delete<ApiResponse<null>>(`/admin/properties/${id}`)
}

export async function fetchAdminResidents() {
  return http.get<ApiResponse<ResidentProfile[]>>('/admin/residents')
}

export async function createAdminResident(payload: ResidentProfilePayload) {
  return http.post<ApiResponse<ResidentProfile>>('/admin/residents', payload)
}

export async function updateAdminResident(id: number, payload: ResidentProfilePayload) {
  return http.put<ApiResponse<ResidentProfile>>(`/admin/residents/${id}`, payload)
}

export async function deleteAdminResident(id: number) {
  return http.delete<ApiResponse<null>>(`/admin/residents/${id}`)
}

export async function fetchAdminChargeItems() {
  return http.get<ApiResponse<ChargeItem[]>>('/admin/charge-items')
}

export async function createAdminChargeItem(payload: ChargeItemPayload) {
  return http.post<ApiResponse<ChargeItem>>('/admin/charge-items', payload)
}

export async function updateAdminChargeItem(id: number, payload: ChargeItemPayload) {
  return http.put<ApiResponse<ChargeItem>>(`/admin/charge-items/${id}`, payload)
}

export async function deleteAdminChargeItem(id: number) {
  return http.delete<ApiResponse<null>>(`/admin/charge-items/${id}`)
}

export async function generateAdminBills(payload: GenerateBillsPayload) {
  return http.post<ApiResponse<BillGenerationResponse>>('/admin/bills/generate', payload)
}

export async function fetchAdminBills() {
  return http.get<ApiResponse<Bill[]>>('/admin/bills')
}

export async function fetchAdminPaymentRecords() {
  return http.get<ApiResponse<PaymentRecord[]>>('/admin/payment-records')
}

export async function refundAdminBill(billId: number) {
  return http.post<ApiResponse<Bill>>(`/admin/bills/${billId}/refund`)
}

export async function fetchAdminWorkOrders() {
  return http.get<ApiResponse<WorkOrder[]>>('/admin/work-orders')
}

export async function fetchAdminWorkOrderDetail(id: number) {
  return http.get<ApiResponse<WorkOrderDetail>>(`/admin/work-orders/${id}`)
}

export async function fetchAdminNotices() {
  return http.get<ApiResponse<Notice[]>>('/admin/notices')
}

export async function fetchAdminNoticeReadRecords(id: number) {
  return http.get<ApiResponse<NoticeReadRecord[]>>(`/admin/notices/${id}/read-records`)
}

export async function createAdminNotice(payload: CreateNoticePayload) {
  return http.post<ApiResponse<Notice>>('/admin/notices', payload)
}

export async function fetchStaffWorkOrders() {
  return http.get<ApiResponse<WorkOrder[]>>('/staff/work-orders')
}

export async function fetchStaffWorkOrderDetail(id: number) {
  return http.get<ApiResponse<WorkOrderDetail>>(`/staff/work-orders/${id}`)
}

export async function updateStaffWorkOrderStatus(id: number, payload: UpdateWorkOrderStatusPayload) {
  return http.patch<ApiResponse<WorkOrder>>(`/staff/work-orders/${id}/status`, payload)
}

export async function fetchStaffProperties() {
  return http.get<ApiResponse<PropertyUnit[]>>('/staff/properties')
}

export async function fetchStaffOwnerInfo(propertyCode: string) {
  return http.get<ApiResponse<StaffOwnerInfo>>(`/staff/properties/${propertyCode}/owner-info`)
}

export async function fetchStaffBillingInfo(propertyCode: string) {
  return http.get<ApiResponse<StaffBillingInfo>>(`/staff/properties/${propertyCode}/billing-info`)
}

export async function fetchStaffInspections() {
  return http.get<ApiResponse<InspectionTask[]>>('/staff/inspections')
}

export async function fetchCommonNotices() {
  return http.get<ApiResponse<Notice[]>>('/common/notices')
}

export async function fetchCommonNoticeDetail(id: number) {
  return http.get<ApiResponse<Notice>>(`/common/notices/${id}`)
}

export async function markCommonNoticeRead(id: number) {
  return http.post<ApiResponse<Notice>>(`/common/notices/${id}/read`)
}

export async function fetchOwnerHome() {
  return http.get<ApiResponse<OwnerHome>>('/owner/home')
}

export async function fetchOwnerBills() {
  return http.get<ApiResponse<Bill[]>>('/owner/bills')
}

export async function fetchOwnerPaymentRecords() {
  return http.get<ApiResponse<PaymentRecord[]>>('/owner/payment-records')
}

export async function payOwnerBill(billId: number, payload: PayBillPayload) {
  return http.post<ApiResponse<PaymentOrder>>(`/owner/bills/${billId}/pay`, payload)
}

export async function confirmOwnerSandboxPayment(paymentNo: string) {
  return http.post<ApiResponse<PaymentRecord>>(`/owner/payments/${paymentNo}/sandbox-confirm`)
}

export async function fetchOwnerWorkOrders() {
  return http.get<ApiResponse<WorkOrder[]>>('/owner/work-orders')
}

export async function fetchOwnerWorkOrderDetail(id: number) {
  return http.get<ApiResponse<WorkOrderDetail>>(`/owner/work-orders/${id}`)
}

export async function createOwnerWorkOrder(payload: CreateWorkOrderPayload) {
  return http.post<ApiResponse<WorkOrder>>('/owner/work-orders', payload)
}

export async function reviewOwnerWorkOrder(id: number, payload: ReviewWorkOrderPayload) {
  return http.post<ApiResponse<WorkOrder>>(`/owner/work-orders/${id}/review`, payload)
}
