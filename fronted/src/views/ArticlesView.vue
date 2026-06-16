<template>
  <div class="articles-page">
    <div class="articles-toolbar">
      <el-button
        type="primary"
        :icon="Plus"
        @click="handleAdd"
        class="action-btn"
        >新增文章</el-button
      >
      <div style="display: flex; gap: 10px; align-items: center">
        <el-input
          v-model="searchText"
          placeholder="搜索文章标题"
          prefix-icon="Search"
          style="width: 240px"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" @click="handleSearch" class="action-btn"
          >搜索</el-button
        >
        <el-button
          @click="
            searchText = '';
            loadArticles();
          "
          class="action-btn"
          >重置</el-button
        >
      </div>
    </div>

    <el-table
      v-loading="loading"
      :data="pagedArticles"
      stripe
      border
      style="width: 100%"
      :header-cell-style="{
        background: '#f5f7fa',
        fontWeight: '600',
        color: '#303133',
      }"
    >
      <el-table-column prop="id" label="ID" width="70" align="center" />
      <el-table-column
        prop="title"
        label="标题"
        min-width="200"
        show-overflow-tooltip
      />
      <el-table-column prop="author" label="作者" width="100" />
      <el-table-column prop="category" label="分类" width="100" align="center">
        <template #default="{ row }">
          <el-tag size="small">{{ row.category }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="date" label="发布日期" width="140" />
      <el-table-column prop="status" label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag
            :type="row.status === '已发布' ? 'success' : 'info'"
            size="small"
            >{{ row.status }}</el-tag
          >
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center">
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
        >共 {{ articles.length }} 条</span
      >
      <el-pagination
        background
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :page-sizes="[5, 10, 20]"
        layout="sizes, prev, pager, next"
        :total="articles.length"
      />
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑文章' : '新增文章'"
      width="520px"
      destroy-on-close
    >
      <el-form
        :model="editForm"
        :rules="editRules"
        ref="editFormRef"
        label-width="80px"
      >
        <el-form-item label="标题" prop="title"
          ><el-input v-model="editForm.title" placeholder="请输入标题"
        /></el-form-item>
        <el-form-item label="作者" prop="author"
          ><el-input v-model="editForm.author" placeholder="请输入作者"
        /></el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select
            v-model="editForm.category"
            placeholder="请选择分类"
            style="width: 100%"
          >
            <el-option
              v-for="c in ['技术', '生活', '新闻', '学习', '娱乐']"
              :key="c"
              :label="c"
              :value="c"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="date"
          ><el-date-picker
            v-model="editForm.date"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
        /></el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="editForm.status" style="width: 100%">
            <el-option label="已发布" value="已发布" />
            <el-option label="草稿" value="草稿" />
          </el-select>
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
  getArticles,
  searchArticles,
  createArticle,
  updateArticle,
  deleteArticle,
} from "@/api";
import { ElMessage, ElMessageBox } from "element-plus";

const page = ref(1);
const pageSize = ref(10);
const searchText = ref("");
const articles = ref([]);
const loading = ref(false);
const dialogVisible = ref(false);
const isEdit = ref(false);
const editForm = ref({
  title: "",
  author: "",
  category: "",
  date: "",
  status: "已发布",
});
const editRules = {
  title: [{ required: true, message: "标题不能为空", trigger: "blur" }],
  author: [{ required: true, message: "作者不能为空", trigger: "blur" }],
  category: [{ required: true, message: "请选择分类", trigger: "change" }],
  date: [{ required: true, message: "请选择日期", trigger: "change" }],
};
const editFormRef = ref(null);

const pagedArticles = computed(() => {
  const start = (page.value - 1) * pageSize.value;
  return articles.value.slice(start, start + pageSize.value);
});

async function loadArticles() {
  loading.value = true;
  try {
    const res = await getArticles();
    if (res.data.code === 200) articles.value = res.data.data;
  } catch {
    ElMessage.error("获取文章列表失败");
  } finally {
    loading.value = false;
  }
}

async function handleSearch() {
  if (!searchText.value.trim()) {
    loadArticles();
    return;
  }
  loading.value = true;
  try {
    const res = await searchArticles(searchText.value);
    if (res.data.code === 200) articles.value = res.data.data;
  } catch {
    ElMessage.error("搜索失败");
  } finally {
    loading.value = false;
  }
}

function handleAdd() {
  isEdit.value = false;
  editForm.value = {
    title: "",
    author: "",
    category: "",
    date: "",
    status: "已发布",
  };
  dialogVisible.value = true;
}
function handleEdit(row) {
  isEdit.value = true;
  editForm.value = { ...row, date: row.date ? row.date.substring(0, 10) : "" };
  dialogVisible.value = true;
}

async function handleSave() {
  try {
    await editFormRef.value.validate();
    if (isEdit.value) {
      const res = await updateArticle(editForm.value.id, editForm.value);
      if (res.data.code === 200) {
        ElMessage.success("更新成功");
        dialogVisible.value = false;
        loadArticles();
      } else ElMessage.error(res.data.msg);
    } else {
      const res = await createArticle(editForm.value);
      if (res.data.code === 200) {
        ElMessage.success("新增成功");
        dialogVisible.value = false;
        loadArticles();
      } else ElMessage.error(res.data.msg);
    }
  } catch {
    /* 校验失败 */
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确认删除文章「${row.title}」吗？此操作不可恢复。`,
      "删除确认",
      {
        confirmButtonText: "确认删除",
        cancelButtonText: "取消",
        type: "warning",
        confirmButtonClass: "el-button--danger",
      },
    );
    const res = await deleteArticle(row.id);
    if (res.data.code === 200) {
      ElMessage.success("删除成功");
      loadArticles();
    } else ElMessage.error(res.data.msg);
  } catch {
    /* 取消 */
  }
}

onMounted(() => loadArticles());
</script>

<style scoped>
.articles-page {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}
.articles-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  flex-wrap: wrap;
  gap: 10px;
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
