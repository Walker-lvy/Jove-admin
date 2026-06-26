<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import axios from "axios";
import { ElMessageBox } from "element-plus";
import {
  Delete,
  Download,
  Refresh,
  RefreshLeft,
  Search,
  Upload
} from "@element-plus/icons-vue";
import { message } from "@/utils/message";
import { listFile, uploadFile, deleteFile } from "@/api/file";
import { getToken, formatToken } from "@/utils/auth";
import type { SysFile } from "@/api/system/types";

const { VITE_API_URL } = import.meta.env;

defineOptions({
  name: "FileManagement"
});

const loading = ref(false);
const dataList = ref<SysFile[]>([]);
const total = ref(0);
const selectedIds = ref<number[]>([]);
const uploadVisible = ref(false);

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  originalName: "",
  bizModule: ""
});

const uploadForm = reactive({
  bizModule: "",
  bizId: ""
});

function formatSize(bytes: number) {
  if (!bytes) return "0 B";
  if (bytes < 1024) return bytes + " B";
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + " KB";
  if (bytes < 1024 * 1024 * 1024)
    return (bytes / (1024 * 1024)).toFixed(2) + " MB";
  return (bytes / (1024 * 1024 * 1024)).toFixed(2) + " GB";
}

const fileTypeColorMap: Record<string, string> = {
  image: "success",
  video: "warning",
  audio: "info",
  doc: "primary"
};

function normalizePage<T>(res: { list?: T[]; total?: number } | T[]) {
  if (Array.isArray(res)) {
    return { list: res, total: res.length };
  }

  return {
    list: res.list ?? [],
    total: res.total ?? 0
  };
}

async function loadData() {
  loading.value = true;
  try {
    const res = await listFile(query);
    const page = normalizePage<SysFile>(res);
    dataList.value = page.list;
    total.value = page.total;
  } finally {
    loading.value = false;
  }
}

function handleQuery() {
  query.pageNum = 1;
  loadData();
}

function resetQuery() {
  query.pageNum = 1;
  query.pageSize = 10;
  query.originalName = "";
  query.bizModule = "";
  loadData();
}

function selectionChange(selection: SysFile[]) {
  selectedIds.value = selection.map(item => item.id);
}

function handleSizeChange(size: number) {
  query.pageSize = size;
  query.pageNum = 1;
  loadData();
}

function handleCurrentChange(page: number) {
  query.pageNum = page;
  loadData();
}

function openUpload() {
  uploadForm.bizModule = "";
  uploadForm.bizId = "";
  uploadVisible.value = true;
}

type TableRow = SysFile | Record<string, any>;

async function handleDelete(row?: TableRow) {
  const ids = row ? [(row as SysFile).id] : selectedIds.value;
  if (!ids.length) {
    message("请选择要删除的文件", { type: "warning" });
    return;
  }

  await ElMessageBox.confirm(
    `确定删除选中的 ${ids.length} 个文件吗？`,
    "提示",
    {
      type: "warning"
    }
  );
  await deleteFile(ids.join(","));
  message("删除成功", { type: "success" });
  loadData();
}

async function onDownload(row: SysFile) {
  try {
    const tokenInfo = getToken();
    const res = await axios.get(`${VITE_API_URL}/file/download/${row.id}`, {
      responseType: "blob",
      headers: {
        Authorization: tokenInfo ? formatToken(tokenInfo.accessToken) : ""
      }
    });
    const blob = res as unknown as Blob;
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = row.originalName;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
  } catch {
    message("下载失败", { type: "error" });
  }
}

async function customUpload(options: any) {
  const { file, onSuccess, onError } = options;
  try {
    const res = await uploadFile(
      file,
      uploadForm.bizModule || undefined,
      uploadForm.bizId || undefined
    );
    message("上传成功", { type: "success" });
    onSuccess?.(res);
    loadData();
  } catch (err: any) {
    message(err.message || "上传失败", { type: "error" });
    onError?.();
  }
}

onMounted(() => {
  loadData();
});
</script>

<template>
  <div v-loading="loading" class="file-page">
    <el-header class="flex justify-between">
      <div class="left-box common-header">
        <h3 class="title">文件管理</h3>
        <p class="desc">管理系统上传的文件与附件</p>
      </div>
      <div class="right-box flex items-center">
        <el-icon class="reload-btn mr-4 btn" @click="loadData">
          <Refresh />
        </el-icon>
        <el-button type="primary" @click="openUpload">
          <el-icon size="16" class="mr-1">
            <Upload />
          </el-icon>
          上传文件
        </el-button>
      </div>
    </el-header>

    <el-header class="search-header">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="文件名">
          <el-input
            v-model="query.originalName"
            clearable
            placeholder="请输入文件名"
            style="width: 220px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="业务模块">
          <el-input
            v-model="query.bizModule"
            clearable
            placeholder="请输入业务模块"
            style="width: 220px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon size="16" class="mr-1">
              <Search />
            </el-icon>
            查询
          </el-button>
          <el-button type="info" @click="resetQuery">
            <el-icon size="14" class="mr-1"><RefreshLeft /></el-icon>
            重置
          </el-button>
          <el-button
            type="danger"
            plain
            :disabled="!selectedIds.length"
            @click="handleDelete()"
          >
            <el-icon size="16" class="mr-1">
              <Delete />
            </el-icon>
            批量删除
          </el-button>
        </el-form-item>
      </el-form>
    </el-header>

    <el-main>
      <div class="table-box">
        <el-table
          :data="dataList"
          border
          height="100%"
          @selection-change="selectionChange"
        >
          <el-table-column type="selection" width="45" align="center" />
          <el-table-column
            prop="originalName"
            label="文件名"
            min-width="180"
            show-overflow-tooltip
          />
          <el-table-column
            prop="bizModule"
            label="业务模块"
            min-width="120"
            show-overflow-tooltip
          />
          <el-table-column label="文件大小" width="120" align="center">
            <template #default="{ row }">
              {{ formatSize(row.fileSize) }}
            </template>
          </el-table-column>
          <el-table-column label="文件类型" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="(fileTypeColorMap[row.fileType] as any) || 'info'">
                {{ row.fileType }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column
            prop="storageType"
            label="存储类型"
            width="100"
            align="center"
          />
          <el-table-column
            prop="createBy"
            label="创建人"
            width="100"
            align="center"
            show-overflow-tooltip
          />
          <el-table-column
            prop="createTime"
            label="创建时间"
            width="170"
            align="center"
            show-overflow-tooltip
          />
          <el-table-column
            label="操作"
            width="170"
            fixed="right"
            align="center"
          >
            <template #default="{ row }">
              <el-button
                link
                type="primary"
                @click="onDownload(row as SysFile)"
              >
                <el-icon size="15" class="mr-1">
                  <Download />
                </el-icon>
                下载
              </el-button>
              <el-button link type="danger" @click="handleDelete(row)">
                <el-icon size="15" class="mr-1">
                  <Delete />
                </el-icon>
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="page-box">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          background
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-main>

    <el-dialog
      v-model="uploadVisible"
      title="上传文件"
      width="520px"
      destroy-on-close
    >
      <el-form label-width="100px">
        <el-form-item label="业务模块">
          <el-input v-model="uploadForm.bizModule" placeholder="选填,如:user" />
        </el-form-item>
        <el-form-item label="业务ID">
          <el-input v-model="uploadForm.bizId" placeholder="选填" />
        </el-form-item>
        <el-form-item label="选择文件">
          <el-upload
            :show-file-list="false"
            :auto-upload="true"
            :http-request="customUpload"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon> 点击上传
            </el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.file-page {
  height: 100%;
  overflow: hidden;

  .reload-btn {
    font-size: 20px;
    cursor: pointer;
    color: var(--ash_deep);

    &:hover {
      color: var(--theme);
    }
  }

  .search-header {
    height: auto;

    .search-form {
      padding: 16px;
      background: #fff;
      border-radius: 4px;
    }

    .el-form-item {
      margin-bottom: 0;
    }
  }

  .el-main {
    height: calc(100% - 138px);
    padding: 16px 16px 0;
  }

  .table-box {
    height: calc(100% - 64px);
    overflow: auto;
  }

  .page-box {
    display: flex;
    justify-content: center;
    width: 100%;
    padding: 16px 0;
  }
}
</style>
