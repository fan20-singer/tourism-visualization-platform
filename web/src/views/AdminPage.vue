<template>
  <div class="page-container">
    <!-- 搜索和操作栏 -->
    <div class="admin-toolbar">
      <div class="search-bar" style="margin-bottom: 0; flex: 1;">
        <input
          class="search-input"
          v-model="keyword"
          placeholder="搜索景点名称、城市或省份..."
          @keyup.enter="search"
        />
        <button class="search-btn" @click="search">搜索</button>
      </div>
      <div style="display: flex; gap: 10px; align-items: center;">
        <span style="color: #64748b; font-size: 13px;">
          <span style="color: #3b82f6; font-weight: 600;">{{ currentUser }}</span>
        </span>
        <button class="logout-btn" @click="doLogout">退出登录</button>
        <button class="add-btn" @click="openAdd">+ 新增景点</button>
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="chart-card">
      <div class="chart-card-header">
        <span class="chart-card-title">景点数据管理</span>
        <span style="color: #64748b; font-size: 13px;">共 {{ totalElements }} 条</span>
      </div>
      <div style="overflow-x: auto;">
        <table class="data-table">
          <thead>
            <tr>
              <th style="width: 60px;">ID</th>
              <th style="min-width: 140px;">名称</th>
              <th>城市</th>
              <th>省份</th>
              <th>星级</th>
              <th>评分</th>
              <th>价格</th>
              <th>销量</th>
              <th>免费</th>
              <th style="min-width: 180px;">简介</th>
              <th style="min-width: 180px;">地址</th>
              <th style="width: 140px;">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in tableData" :key="item.id">
              <td style="color: #64748b; font-size: 12px;">{{ item.id }}</td>
              <td style="color: #e2e8f0; max-width: 160px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;" :title="item.name">
                {{ item.name }}
              </td>
              <td>{{ item.city }}</td>
              <td>{{ item.province }}</td>
              <td>
                <span v-if="item.starLevel === '5A'" class="tag tag-gold">5A</span>
                <span v-else-if="item.starLevel === '4A'" class="tag tag-purple">4A</span>
                <span v-else-if="item.starLevel === '3A'" class="tag tag-green">3A</span>
                <span v-else class="tag tag-gray">未评级</span>
              </td>
              <td>{{ item.score?.toFixed(1) || '-' }}</td>
              <td>¥{{ item.price || 0 }}</td>
              <td>{{ (item.sales || 0).toLocaleString() }}</td>
              <td>
                <span v-if="item.isFree" style="color: #10b981;">免费</span>
                <span v-else style="color: #94a3b8;">收费</span>
              </td>
              <td style="max-width: 180px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-size: 12px; color: #94a3b8;" :title="item.intro">
                {{ item.intro || '-' }}
              </td>
              <td style="max-width: 180px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-size: 12px; color: #94a3b8;" :title="item.address">
                {{ item.address || '-' }}
              </td>
              <td>
                <div class="action-btns">
                  <button class="act-btn edit" @click="openEdit(item)">编辑</button>
                  <button class="act-btn del" @click="confirmDelete(item)">删除</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页 -->
      <div class="pagination" v-if="totalPages > 0">
        <button class="page-btn" :disabled="currentPage <= 1" @click="goPage(currentPage - 1)">上一页</button>
        <button
          v-for="p in displayPages" :key="p"
          class="page-btn" :class="{ active: p === currentPage }"
          @click="goPage(p)"
        >{{ p }}</button>
        <button class="page-btn" :disabled="currentPage >= totalPages" @click="goPage(currentPage + 1)">下一页</button>
        <span style="color: #94a3b8; font-size: 13px; align-self: center; margin-left: 12px;">
          共 {{ totalPages }} 页 / {{ totalElements }} 条
        </span>
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <Teleport to="body">
      <div class="modal-overlay" v-if="showForm" @click.self="showForm = false">
        <div class="form-modal">
          <div class="modal-header">
            <span class="modal-title">{{ isEdit ? '编辑景点' : '新增景点' }}</span>
            <button class="modal-close" @click="showForm = false">✕</button>
          </div>
          <div class="form-body">
            <div class="form-row">
              <div class="form-group">
                <label>景点名称 <span class="required">*</span></label>
                <input class="form-input" v-model="form.name" placeholder="请输入景点名称" />
              </div>
              <div class="form-group">
                <label>城市</label>
                <input class="form-input" v-model="form.city" placeholder="如：三亚市" />
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>省份</label>
                <input class="form-input" v-model="form.province" placeholder="如：海南省" />
              </div>
              <div class="form-group">
                <label>星级评级</label>
                <select class="form-input" v-model="form.starLevel">
                  <option value="">未评级</option>
                  <option value="5A">5A</option>
                  <option value="4A">4A</option>
                  <option value="3A">3A</option>
                  <option value="2A">2A</option>
                  <option value="A">A</option>
                </select>
              </div>
            </div>
            <div class="form-row form-row-4">
              <div class="form-group">
                <label>评分</label>
                <input class="form-input" type="number" step="0.1" min="0" max="5" v-model.number="form.score" placeholder="0~5" />
              </div>
              <div class="form-group">
                <label>价格 (¥)</label>
                <input class="form-input" type="number" step="1" min="0" v-model.number="form.price" placeholder="门票价格" />
              </div>
              <div class="form-group">
                <label>销量</label>
                <input class="form-input" type="number" min="0" v-model.number="form.sales" placeholder="评论/销量数" />
              </div>
              <div class="form-group">
                <label>是否免费</label>
                <select class="form-input" v-model.number="form.isFree">
                  <option :value="0">收费</option>
                  <option :value="1">免费</option>
                </select>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group" style="flex: 1;">
                <label>经度</label>
                <input class="form-input" type="number" step="0.000001" v-model.number="form.longitude" placeholder="自动或手动填写" />
              </div>
              <div class="form-group" style="flex: 1;">
                <label>纬度</label>
                <input class="form-input" type="number" step="0.000001" v-model.number="form.latitude" placeholder="自动或手动填写" />
              </div>
            </div>
            <div class="form-group">
              <label>具体地址</label>
              <input class="form-input" v-model="form.address" placeholder="例如：海南省三亚市吉阳区..." />
            </div>
            <div class="form-group">
              <label>景点简介</label>
              <textarea class="form-input form-textarea" v-model="form.intro" rows="4" placeholder="请输入景点简介..."></textarea>
            </div>
          </div>
          <div class="form-footer">
            <button class="btn-cancel" @click="showForm = false">取消</button>
            <button class="btn-submit" @click="submitForm" :disabled="saving">
              {{ saving ? '保存中...' : '保存' }}
            </button>
          </div>
        </div>
      </div>
    </Teleport>

    <!-- 删除确认弹窗 -->
    <Teleport to="body">
      <div class="modal-overlay" v-if="showDelete" @click.self="showDelete = false">
        <div class="confirm-dialog">
          <div style="font-size: 48px; text-align: center; margin-bottom: 12px;">⚠</div>
          <div style="font-size: 16px; font-weight: 600; text-align: center; margin-bottom: 8px;">确认删除</div>
          <div style="font-size: 14px; color: #94a3b8; text-align: center; margin-bottom: 24px;">
            确定要删除景点 <strong style="color: #f59e0b;">「{{ deleteTarget?.name }}」</strong> 吗？此操作不可恢复。
          </div>
          <div style="display: flex; gap: 12px; justify-content: center;">
            <button class="btn-cancel" @click="showDelete = false">取消</button>
            <button class="btn-danger" @click="doDelete" :disabled="saving">
              {{ saving ? '删除中...' : '确认删除' }}
            </button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getList, createAttraction, updateAttraction, deleteAttraction } from '../api'

const router = useRouter()
const keyword = ref('')
const tableData = ref([])
const currentPage = ref(1)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = 15
const currentUser = ref(localStorage.getItem('admin_user') || '管理员')

// 表单状态
const showForm = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const editId = ref(null)
const form = ref(getEmptyForm())

// 删除状态
const showDelete = ref(false)
const deleteTarget = ref(null)

const displayPages = computed(() => {
  const pages = []
  const start = Math.max(1, currentPage.value - 2)
  const end = Math.min(totalPages.value, currentPage.value + 2)
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})

function getEmptyForm() {
  return {
    name: '',
    city: '',
    province: '',
    starLevel: '',
    score: null,
    price: null,
    sales: null,
    isFree: 0,
    longitude: null,
    latitude: null,
    address: '',
    intro: ''
  }
}

async function loadTable() {
  try {
    const res = await getList(keyword.value || null, currentPage.value, pageSize)
    tableData.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) {
    console.error('数据加载失败:', e)
    alert('数据加载失败，请检查后端服务')
  }
}

function search() {
  currentPage.value = 1
  loadTable()
}

function goPage(p) {
  if (p < 1 || p > totalPages.value) return
  currentPage.value = p
  loadTable()
}

function openAdd() {
  isEdit.value = false
  editId.value = null
  form.value = getEmptyForm()
  showForm.value = true
}

function openEdit(item) {
  isEdit.value = true
  editId.value = item.id
  form.value = {
    name: item.name || '',
    city: item.city || '',
    province: item.province || '',
    starLevel: item.starLevel || '',
    score: item.score,
    price: item.price,
    sales: item.sales,
    isFree: item.isFree || 0,
    longitude: item.longitude,
    latitude: item.latitude,
    address: item.address || '',
    intro: item.intro || ''
  }
  showForm.value = true
}

async function submitForm() {
  if (!form.value.name.trim()) {
    alert('景点名称不能为空')
    return
  }
  saving.value = true
  try {
    if (isEdit.value) {
      await updateAttraction(editId.value, form.value)
    } else {
      await createAttraction(form.value)
    }
    showForm.value = false
    alert(isEdit.value ? '修改成功' : '新增成功')
    loadTable()
  } catch (e) {
    console.error('保存失败:', e)
    alert('保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

function confirmDelete(item) {
  deleteTarget.value = item
  showDelete.value = true
}

async function doDelete() {
  saving.value = true
  try {
    await deleteAttraction(deleteTarget.value.id)
    showDelete.value = false
    alert('删除成功')
    loadTable()
  } catch (e) {
    console.error('删除失败:', e)
    alert('删除失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

function doLogout() {
  if (confirm('确定要退出登录吗？')) {
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_user')
    router.push('/login')
  }
}

onMounted(() => {
  loadTable()
})
</script>

<style scoped>
/* 工具栏 */
.admin-toolbar {
  display: flex;
  gap: 16px;
  align-items: center;
  margin-bottom: 16px;
}

.add-btn {
  padding: 9px 20px;
  background: #3b82f6;
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  white-space: nowrap;
  transition: opacity 0.2s;
}
.add-btn:hover { opacity: 0.9; }

.logout-btn {
  padding: 8px 16px;
  background: transparent;
  color: #94a3b8;
  border: 1px solid #334155;
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s;
}
.logout-btn:hover {
  color: #ef4444;
  border-color: #ef4444;
  background: rgba(239, 68, 68, 0.1);
}

/* 操作按钮 */
.action-btns {
  display: flex;
  gap: 6px;
}

.act-btn {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  border: none;
  transition: all 0.2s;
}
.act-btn.edit {
  background: rgba(59, 130, 246, 0.15);
  color: #60a5fa;
}
.act-btn.edit:hover { background: rgba(59, 130, 246, 0.3); }
.act-btn.del {
  background: rgba(239, 68, 68, 0.15);
  color: #f87171;
}
.act-btn.del:hover { background: rgba(239, 68, 68, 0.3); }

/* 标签 */
.tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}
.tag-gold  { background: rgba(245,158,11,0.15); color: #f59e0b; }
.tag-purple { background: rgba(139,92,246,0.15); color: #8b5cf6; }
.tag-green  { background: rgba(16,185,129,0.15); color: #10b981; }
.tag-gray   { background: rgba(100,116,139,0.15); color: #64748b; }

/* 弹窗 */
.modal-overlay {
  position: fixed;
  top: 0; left: 0;
  width: 100vw; height: 100vh;
  background: rgba(0,0,0,0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.form-modal {
  width: 680px;
  max-height: 85vh;
  background: #111827;
  border: 1px solid #1e293b;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.confirm-dialog {
  width: 400px;
  background: #111827;
  border: 1px solid #1e293b;
  border-radius: 12px;
  padding: 32px;
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  border-bottom: 1px solid #1e293b;
}

.modal-title {
  font-size: 16px;
  font-weight: 600;
  color: #e2e8f0;
}

.modal-close {
  width: 30px; height: 30px;
  border: 1px solid #334155;
  background: transparent;
  color: #94a3b8;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.modal-close:hover { color: #fff; border-color: #ef4444; }

.form-body {
  padding: 20px 24px;
  overflow-y: auto;
  flex: 1;
}

.form-row {
  display: flex;
  gap: 16px;
  margin-bottom: 14px;
}
.form-row-4 { /* 4列 */ }

.form-group {
  flex: 1;
  min-width: 0;
}
.form-group label {
  display: block;
  font-size: 13px;
  color: #94a3b8;
  margin-bottom: 6px;
}
.required { color: #ef4444; }

.form-input {
  width: 100%;
  padding: 8px 12px;
  background: #0f172a;
  border: 1px solid #1e293b;
  border-radius: 6px;
  color: #e2e8f0;
  font-size: 13px;
  outline: none;
  transition: border-color 0.2s;
}
.form-input:focus { border-color: #3b82f6; }
select.form-input { cursor: pointer; }

.form-textarea {
  resize: vertical;
  min-height: 80px;
  font-family: inherit;
}

.form-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid #1e293b;
}

.btn-cancel, .btn-submit, .btn-danger {
  padding: 8px 24px;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  border: none;
  transition: all 0.2s;
}
.btn-cancel {
  background: #1e293b;
  color: #94a3b8;
}
.btn-cancel:hover { background: #334155; }
.btn-submit {
  background: #3b82f6;
  color: #fff;
}
.btn-submit:hover { opacity: 0.9; }
.btn-submit:disabled { opacity: 0.5; cursor: not-allowed; }
.btn-danger {
  background: #ef4444;
  color: #fff;
}
.btn-danger:hover { background: #dc2626; }
.btn-danger:disabled { opacity: 0.5; cursor: not-allowed; }
</style>
