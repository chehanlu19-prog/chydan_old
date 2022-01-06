<template>
  <div class="x-upload">
    <el-upload
      ref="XUpload"
      v-bind="$attrs"
      v-on="$listeners"
      list-type="picture-card"
      action="/admin/sys-file/upload"
      :headers="headers"
      :limit="1"
      :fileList="fileList"
      :before-upload="beforePicUpload"
      :on-success="(...args) => handleUploadSuccess(args)"
      :on-remove="(...args) => handleUploadRemove(args)"
      :on-preview="handlePictureCardPreview"
      class="avatar-uploader"
      :disabled="disabled"
    >
      <i class="el-icon-plus"></i>
    </el-upload>
    <el-dialog width="65%" :visible.sync="dialogVisible" :append-to-body="true">
      <img width="100%" :src="dialogImageUrl" alt />
    </el-dialog>
  </div>
</template>
<script>
 /**
 * @author: jiny.zhang
 * @date: 2021/12/16 17:00
 * @description: 封装图片上传组件，当前组件仅支持上传一张
 */
import store from "@/store";
export default {
  props: {
    imgData: {
      type: Object,
      default: ()=>{}
    },
    sizeLimit: {
      type: Number,
      default: 1.8
    },
    api: {
      type: String,
      default: '/admin/sys-file/upload'
    },
    disabled: {
      type: Boolean,
      default: false
    }
  },
  computed: {
    savePicUrl() {
      return this.api
    }
  },
  data() {
    return {
      fileList: [],
      dialogImageUrl: '',
      dialogVisible: false,
      headers: {
          Authorization: "Bearer " + store.getters.access_token,
      }
    }
  },
  watch: {
    imgData: {
      handler(newVal) {
        this.fileList = []
        if (newVal && newVal.ImageContent) {
          this.fileList.push(newVal)
        }
        this.$nextTick(() => {
          const el = this.$refs.XUpload.$el
          if (newVal && newVal.ImageContent) {
            el.children[1].style.display = 'none'
          } else {
            el.children[1].style.display = 'inline-block'
          }
        })
      },
      immediate: true
    }
  },
  methods: {
    /* 图片格式校验 */
    beforePicUpload(file) {
      return new Promise((resolve, reject) => {
        // console.log('图片大小', file.size / 1024 / 1024)
        const sizeLimit = file.size / 1024 / 1024 > this.sizeLimit // 正常图片上传不能超过2M
        const isJPG = file.type === 'image/jpeg'
        const isPNG = file.type === 'image/png'
        const isBMP = file.type === 'image/bmp'
        if (sizeLimit) {
          this.$message.error(`上传图片大小不能超过${this.sizeLimit}MB!` )
          reject(new Error(`上传图片大小不能超过${this.sizeLimit}MB!`))
        } else {
          if (isJPG || isPNG || isBMP) {
              console.log('当前图片大小', file.size / 1024 / 1024)
              resolve(file)
            // })
          } else {
            this.$message.error('上传图片只能是jpg、jpeg、png或者bmp格式!')
            reject(new Error('上传图片只能是jpg、jpeg、png或者bmp格式!'))
          }
        }
      })
    },
    /* 图片上传成功 */
    async handleUploadSuccess([res], typ) {
      if (res.code == 0) {
        const url = res.data
        url.ImageContent = res.data.id
        this.$emit('update:imgData', url)
      } else {
        this.$message.warning('上传失败！')
        this.fileList = []
        this.$emit('update:imgData', {})
      }
    },
    /* 图片移除 */
    handleUploadRemove([file], typ) {
      this.$emit('update:imgData', {})
    },
    /* 图片预览 */
    handlePictureCardPreview(file) {
      this.dialogImageUrl = file.url
      this.dialogVisible = true
    }
  }
}
</script>
<style lang="scss" scoped>
.x-upload[disabled="disabled"] .avatar-uploader ::v-deep {
  .el-upload.el-upload--picture-card{
    display: none !important;
  }
}
::v-deep .el-dialog__title{
  padding: 0 !important;
}
.avatar-uploader ::v-deep {
  text-align: left;
  display: block;
  .el-upload-list {
    text-align: left;
    .el-upload-list__item {
      width: 160px;
      height: 160px;
    }
  }
  .el-upload {
    width: 160px;
    height: 160px;
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
  }
  .el-upload:hover {
    border-color: #409EFF;
  }
}
</style>
