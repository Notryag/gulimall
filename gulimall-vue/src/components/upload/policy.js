import http from '@/utils/httpRequest.js'

export function policy() {
  return http({
    url: http.adornUrl('/thirdparty/oss/policy'),
    method: 'get',
    params: http.adornParams({})
  }).then(({ data }) => data)
}
