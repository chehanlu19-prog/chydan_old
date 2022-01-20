<template>
  <div>
    <!-- 导入对话框 -->
    <el-dialog
      :title="title"
      :visible.sync="upload.open"
      width="400px"
      append-to-body
    >
      <el-upload
        ref="upload"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="headers"
        :action="url"
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :auto-upload="false"
        drag
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">
          将文件拖到此处，或
          <em>点击上传</em>
        </div>
        <div class="el-upload__tip text-center" slot="tip">
          <span>仅允许导入xls、xlsx格式文件。</span>
<!--          <el-link-->
<!--            type="primary"-->
<!--            :underline="false"-->
<!--            style="font-size:12px;vertical-align: baseline;"-->
<!--            @click="downExcelTemp"-->
<!--            v-if="tempUrl"-->
<!--          >下载模板-->
<!--          </el-link>-->
        </div>
      </el-upload>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitFileForm" :loading="buttonloading">确 定</el-button>
        <el-button @click="upload.open = false">取 消</el-button>
      </div>
    </el-dialog>

    <!--校验失败错误数据-->
    <el-dialog title="校验失败数据" :visible.sync="errorVisible">
      <el-table :data="errorData">
        <el-table-column
          property="lineNum"
          label="行号"
          width="50"
        ></el-table-column>
        <el-table-column
          property="errors"
          label="错误描述"
          show-overflow-tooltip
        >
          <template slot-scope="scope">
            <el-tag
              type="danger"
              v-for="error in scope.row.errors"
              :key="error"
            >{{ error }}
            </el-tag
            >
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import store from "@/store";

export default {
  name: "ExcelUploadCore",
  components: {},
  props: {
    url: {
      type: String
    },
    title: {
      type: String
    },
    tempUrl: {
      type: String
    }
  },
  data() {
    return {
      upload: {
        open: false,
        isUploading: false
      },
      errorVisible: false,
      errorData: [],
      searchForm:{},
      buttonloading:false
    };
  },
  computed: {
    headers: function () {
      const tenantId = store.getters.userInfo.tenantId
      return {
        'Authorization': "Bearer " + store.getters.access_token,
        'TENANT-ID': tenantId ? tenantId : '1'
      };
    }
  },
  methods: {
    downExcelTemp() {
      this.downBlobFile(this.tempUrl, {}, "temp.xlsx");
    },
    handleFileUploadProgress() {
      this.upload.isUploading = true;
    },
    handleFileSuccess(response) {
      this.buttonloading = false;
      this.upload.isUploading = false;
      this.upload.open = false;
      this.$refs.upload.clearFiles();

      // 导入成功
      if (response.code === 0) {
        // this.$message.success(response.msg);
        this.$message({
          type:"info",
          message:response.msg,
          duration:5000
        })
        this.download(response.data)
        // 刷新表格
        this.$emit("refreshDataList");
      } else {
        // this.$message.error(response.msg);
        this.$message({
          type:"warning",
          message:response.msg,
          duration:5000
        })
        // this.errorVisible = true;
        this.errorData = response.data;
        this.$refs.upload.clearFiles();
      }
    },
    submitFileForm() {
      this.buttonloading = true;
      this.$refs.upload.submit();
    },
    show() {
      this.upload.isUploading = false;
      this.upload.open = true;
      this.buttonloading = false;
    },
    download(data) {
      this.downBlobFile(
        "/core/corebizfile/" + data.bucket + "/" + data.filename,
        this.searchForm,
        data.filename
      );
    },
  }
};
</script>
