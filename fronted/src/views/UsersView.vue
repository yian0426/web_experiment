<template>
  <div class="user-page">
    <div
      style="
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 15px;
        flex-wrap: wrap;
        gap: 10px;
      "
    >
      <div>
        <el-button
          type="primary"
          :icon="Plus"
          @click="handleAdd"
          class="action-btn"
          >新增</el-button
        >
      </div>
      <div style="display: flex; gap: 10px; align-items: center">
        <el-input
          v-model="searchText"
          placeholder="按姓名搜索"
          prefix-icon="Search"
          style="width: 240px"
          clearable
          @keyup.enter="handleSearch"
        ></el-input>
        <el-button type="primary" @click="handleSearch" class="action-btn"
          >搜索</el-button
        >
        <el-button
          @click="
            searchText = '';
            loadUsers();
          "
          class="action-btn"
          >重置</el-button
        >
      </div>
    </div>

    <el-table
      v-loading="loading"
      :data="pagedUsers"
      stripe
      border
      style="width: 100%"
      :header-cell-style="{
        background: '#f5f7fa',
        fontWeight: '600',
        color: '#303133',
      }"
    >
      <el-table-column prop="index" label="序号" width="70" align="center" />
      <el-table-column prop="date" label="日期" width="140" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="province" label="省份" width="100" />
      <el-table-column prop="city" label="城市" width="100" />
      <el-table-column
        prop="address"
        label="地址"
        min-width="200"
        show-overflow-tooltip
      />
      <el-table-column prop="zip" label="邮编" width="90" align="center" />
      <el-table-column label="操作" width="140" align="center">
        <template #default="{ row }">
          <el-button
            type="primary"
            link
            size="small"
            @click="handleEdit(row)"
            class="link-btn"
            >编辑</el-button
          >
          <el-button
            type="danger"
            link
            size="small"
            @click="handleDelete(row)"
            class="link-btn"
            >删除</el-button
          >
        </template>
      </el-table-column>
    </el-table>

    <div
      style="
        margin-top: 20px;
        display: flex;
        justify-content: flex-end;
        align-items: center;
        gap: 10px;
      "
    >
      <span style="color: #606266; font-size: 13px"
        >共 {{ users.length }} 条
      </span>
      <el-pagination
        background
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :page-sizes="[5, 10, 20, 50]"
        layout="sizes, prev, pager, next"
        :total="users.length"
      />
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑用户' : '新增用户'"
      width="500px"
      destroy-on-close
    >
      <el-form
        :model="editForm"
        :rules="editRules"
        ref="editFormRef"
        label-width="80px"
      >
        <el-form-item label="姓名" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="日期" prop="date">
          <el-date-picker
            v-model="editForm.date"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="省份">
          <el-input v-model="editForm.province" placeholder="请输入省份" />
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="editForm.city" placeholder="请输入城市" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="editForm.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="邮编">
          <el-input v-model="editForm.zip" placeholder="请输入邮编" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { Plus, Search } from "@element-plus/icons-vue";
import {
  getUsers,
  searchUsers,
  deleteUser,
  createUser,
  updateUser,
} from "@/api";
import { ElMessage, ElMessageBox } from "element-plus";

const page = ref(1);
const pageSize = ref(5);
const searchText = ref("");
const users = ref([]);
const loading = ref(false);

// 新增/编辑对话框
const dialogVisible = ref(false);
const isEdit = ref(false);
const editForm = ref({
  name: "",
  province: "",
  city: "",
  address: "",
  zip: "",
  date: "",
});
const editRules = {
  name: [{ required: true, message: "姓名不能为空", trigger: "blur" }],
  date: [{ required: true, message: "日期不能为空", trigger: "change" }],
};
const editFormRef = ref(null);

/** 从后端加载用户列表 */
async function loadUsers() {
  loading.value = true;
  try {
    const res = await getUsers();
    if (res.data.code === 200) {
      users.value = res.data.data.map((u, i) => ({ ...u, index: i + 1 }));
    }
  } catch {
    ElMessage.error("获取用户列表失败，请确认后端服务已启动");
  } finally {
    loading.value = false;
  }
}

/** 搜索用户 */
async function handleSearch() {
  if (!searchText.value.trim()) {
    loadUsers();
    return;
  }
  loading.value = true;
  try {
    const res = await searchUsers(searchText.value);
    if (res.data.code === 200) {
      users.value = res.data.data.map((u, i) => ({ ...u, index: i + 1 }));
    }
  } catch {
    ElMessage.error("搜索失败");
  } finally {
    loading.value = false;
  }
}

/** 删除用户 */
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确认删除用户「${row.name}」吗？此操作不可恢复。`,
      "删除确认",
      {
        confirmButtonText: "确认删除",
        cancelButtonText: "取消",
        type: "warning",
        confirmButtonClass: "el-button--danger",
      },
    );
    const res = await deleteUser(row.id);
    if (res.data.code === 200) {
      ElMessage.success("删除成功");
      loadUsers();
    } else {
      ElMessage.error(res.data.msg || "删除失败");
    }
  } catch {
    /* 取消 */
  }
}

/** 新增用户 */
function handleAdd() {
  isEdit.value = false;
  editForm.value = {
    name: "",
    province: "",
    city: "",
    address: "",
    zip: "",
    date: "",
  };
  dialogVisible.value = true;
}

/** 编辑用户 */
function handleEdit(row) {
  isEdit.value = true;
  editForm.value = { ...row };
  dialogVisible.value = true;
}

/** 保存（新增/编辑） */
async function handleSave() {
  try {
    await editFormRef.value.validate();
    if (isEdit.value) {
      const res = await updateUser(editForm.value.id, editForm.value);
      if (res.data.code === 200) {
        ElMessage.success("更新成功");
        dialogVisible.value = false;
        loadUsers();
      } else {
        ElMessage.error(res.data.msg || "更新失败");
      }
    } else {
      const res = await createUser(editForm.value);
      if (res.data.code === 200) {
        ElMessage.success("新增成功");
        dialogVisible.value = false;
        loadUsers();
      } else {
        ElMessage.error(res.data.msg || "新增失败");
      }
    }
  } catch {
    /* 校验失败 */
  }
}

const pagedUsers = computed(() => {
  const start = (page.value - 1) * pageSize.value;
  return users.value.slice(start, start + pageSize.value);
});

onMounted(() => {
  loadUsers();
});
</script>

<style scoped>
.user-page {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}
.action-btn {
  transition: all 0.25s ease;
}
.action-btn:active {
  transform: scale(0.95);
}
.link-btn {
  transition: all 0.2s ease;
}
.link-btn:active {
  transform: scale(0.9);
}
</style>
