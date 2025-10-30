import request from '@/tool/request'

export function getJobList(params) {
  return request({
    url: '/job/list',
    method: 'get',
    params
  })
}

/**
 * 根据 ID 获取单个岗位的详细信息
 * @param {number} jobId 岗位ID
 * @returns {Promise}
 */
export function getJobByIdService(jobId) {
  return request({
    url: `/resume/api/jobs/${jobId}`,
    method: 'get'
  });
} 