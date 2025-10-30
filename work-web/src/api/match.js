import request from "@/tool/request.js"

/**
 * 发起一个匹配请求，这将启动一个异步的匹配任务。
 * @param {object} postData - 包含简历文本、地点和薪资要求的对象。
 * @returns {Promise<any>} - 返回一个Promise，解析后是后端返回的响应，
 *                           其中应包含一个requestCode（任务ID）。
 */
export const startMatchRequestService = (postData) => {
    // 这个接口 /advice 启动匹配任务并返回任务ID
    return request.post('/advice', postData);
};

/**
 * 根据任务ID查询匹配结果。
 * @param {string} requestCode - 启动匹配任务时获取的任务ID。
 * @returns {Promise<any>} - 返回一个Promise，解析后是匹配的结果。
 *                           如果任务尚未完成，后端可能会返回特定状态。
 */
export const getMatchResultService = (requestCode) => {
    // 这个接口 /advice/result/{id} 用于轮询获取最终结果
    return request.get(`/advice/result/${requestCode}`);
};

// 异步匹配任务 - 发起请求
export const startMatchingService = (data) => {
    return request.post('/match/start', data);
}

// 异步匹配任务 - 轮询状态
export const getMatchingStatusService = (requestCode) => {
    return request.get(`/match/status/${requestCode}`);
}
