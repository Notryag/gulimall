<template>
  <div>
    <el-upload
      ref="uploader"
      action=""
      accept="image/jpeg,image/png"
      multiple
      :list-type="listType"
      :file-list="fileList"
      :before-upload="validateImage"
      :http-request="uploadToOss"
      :on-remove="handleRemove"
      :on-success="handleUploadSuccess"
      :on-error="showUploadError"
      :on-preview="handlePreview"
      :limit="maxCount"
      :on-exceed="handleExceed"
      :show-file-list="showFile">
      <i class="el-icon-plus"></i>
    </el-upload>
    <el-dialog :visible.sync="dialogVisible">
      <img width="100%" :src="dialogImageUrl" alt="">
    </el-dialog>
  </div>
</template>

<script>
import { showUploadError, uploadToOss, validateImage } from './upload'

export default {
  name: 'multiUpload',
  props: {
    value: {
      type: Array,
      default: () => []
    },
    maxCount: {
      type: Number,
      default: 30
    },
    listType: {
      type: String,
      default: 'picture-card'
    },
    showFile: {
      type: Boolean,
      default: true
    }
  },
  data() {
    return {
      fileList: [],
      publishedUrls: [],
      dialogVisible: false,
      dialogImageUrl: ''
    }
  },
  watch: {
    value: {
      immediate: true,
      deep: true,
      handler(value) {
        const urls = value || []
        // 保留 Element UI 中正在上传的文件，避免 v-model 回写时重置列表。
        if (urls.length === this.publishedUrls.length &&
            urls.every((url, index) => url === this.publishedUrls[index])) {
          return
        }

        if (this.$refs.uploader) {
          this.$refs.uploader.abort()
        }
        this.publishedUrls = urls.slice()
        this.fileList = urls.map(url => ({ name: url.slice(url.lastIndexOf('/') + 1), url }))
      }
    }
  },
  methods: {
    validateImage,
    uploadToOss,
    showUploadError,
    emitInput(files) {
      const urls = files.filter(file => file.status === 'success').map(file => file.url)
      this.publishedUrls = urls.slice()
      this.$emit('input', urls)
    },
    handleUploadSuccess({ url }, file, files) {
      if (file.url && file.url.startsWith('blob:')) {
        URL.revokeObjectURL(file.url)
      }
      this.$set(file, 'url', url)
      this.emitInput(files)
    },
    handleRemove(file, files) {
      this.emitInput(files)
    },
    handlePreview(file) {
      this.dialogImageUrl = file.url
      this.dialogVisible = true
    },
    handleExceed() {
      this.$message.warning('最多只能上传 ' + this.maxCount + ' 张图片')
    }
  }
}
</script>
