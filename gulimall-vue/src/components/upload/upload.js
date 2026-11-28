import { policy } from './policy'
import { getUUID } from '@/utils'

export function validateImage(file) {
  if (!['image/jpeg', 'image/png'].includes(file.type)) {
    this.$message.error('请上传 JPG 或 PNG 图片')
    return false
  }
  if (file.size > 10 * 1024 * 1024) {
    this.$message.error('图片不能超过 10MB')
    return false
  }
  return true
}

export function uploadToOss({ file, onSuccess, onError }) {
  const controller = new AbortController()
  sendUpload(file, controller.signal).then(
    result => { if (!controller.signal.aborted) onSuccess(result) },
    error => { if (!controller.signal.aborted) onError(error) }
  )
  return { abort: () => controller.abort() }
}

async function sendUpload(file, signal) {
  const { code, data, msg } = await policy()
  if (code !== 0 || !data || !data.host || !data.dir || !data.fields) {
    throw new Error(msg || '获取 OSS 上传签名失败')
  }

  const extension = file.type === 'image/png' ? '.png' : '.jpg'
  const key = data.dir + getUUID() + extension
  const form = new FormData()
  Object.keys(data.fields).forEach(name => form.append(name, data.fields[name]))
  form.append('key', key)
  form.append('Content-Type', file.type)
  form.append('file', file)

  const response = await fetch(data.host, { method: 'POST', body: form, signal })
  if (!response.ok) {
    const content = await response.text()
    const ossError = content.match(/<Code>([^<]+)<\/Code>/)
    throw new Error(ossError ? 'OSS 上传失败：' + ossError[1] : 'OSS 上传失败，HTTP ' + response.status)
  }
  return { url: data.host.replace(/\/$/, '') + '/' + key }
}

export function showUploadError(error) {
  const response = error.response
  this.$message.error((response && response.data && response.data.msg) || error.message || '图片上传失败')
}
