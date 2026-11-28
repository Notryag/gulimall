<template>
  <div>
    <el-upload
      action=""
      accept="image/jpeg,image/png"
      list-type="picture"
      :multiple="false"
      :file-list="fileList"
      :show-file-list="Boolean(value)"
      :disabled="uploading"
      :before-upload="validateImage"
      :http-request="uploadToOss"
      :on-remove="handleRemove"
      :on-success="handleUploadSuccess"
      :on-error="handleUploadError"
      :on-preview="handlePreview">
      <el-button size="small" type="primary">点击上传</el-button>
      <div slot="tip" class="el-upload__tip">只能上传 JPG、PNG 文件，且不超过 10 MB</div>
    </el-upload>
    <el-dialog :visible.sync="dialogVisible">
      <img width="100%" :src="previewUrl" alt="">
    </el-dialog>
  </div>
</template>

<script>
import { showUploadError, uploadToOss, validateImage } from './upload'

export default {
  name: 'singleUpload',
  props: {
    value: String
  },
  data() {
    return {
      uploading: false,
      dialogVisible: false,
      previewUrl: ''
    }
  },
  computed: {
    fileList() {
      if (!this.value) {
        return []
      }
      return [{
        name: this.value.slice(this.value.lastIndexOf('/') + 1),
        url: this.value
      }]
    }
  },
  methods: {
    validateImage,
    uploadToOss(options) {
      this.uploading = true
      return uploadToOss(options)
    },
    handleUploadSuccess(response) {
      this.uploading = false
      this.$emit('input', response.url)
    },
    handleUploadError(error) {
      this.uploading = false
      showUploadError.call(this, error)
    },
    handleRemove() {
      this.$emit('input', '')
    },
    handlePreview(file) {
      this.previewUrl = file.url
      this.dialogVisible = true
    }
  }
}
</script>
