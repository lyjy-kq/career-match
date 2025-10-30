import request from "@/tool/request.js"

// 获取首页统计数据
export const getHomePageStatistics = () => {
    return request.get('/statistics/home');
};

// 增加访问量
export const incrementPageViews = () => {
    return request.post('/statistics/increment/page-views');
};

// 增加学习样本量
export const incrementLearningSamples = () => {
    return request.post('/statistics/increment/learning-samples');
};

// 增加职业推荐数量
export const incrementCareerRecommendations = () => {
    return request.post('/statistics/increment/career-recommendations');
};

// 获取训练数据数量
export const getTrainingDataCount = () => {
    return request.get('/statistics/training-data-count');
};

// 初始化统计数据
export const initializeStatistics = () => {
    return request.post('/statistics/initialize');
}; 