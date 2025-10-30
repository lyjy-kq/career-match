import request from "@/tool/request.js"

export const getChinaAvgService=()=>{
    return  request.get('/overall/provinceAvg');
};
export const getProvinceDataService=(params)=>{
    return  request.get('/overall/province',{params:{provinceName:params}});
};
export const getQualificationSalaryService=()=>{
    return  request.get('/overall/qualification');
};
export const getMajor=(company)=>{
    return request.post('/companyMajor', company).then(response => {
        return response.data; // 返回 response.data
    })
};
export const getExpSalaryService=()=>{
    return  request.get('/overall/experience');
};
export const getSectionService=()=>{
    return  request.get('/overall/field');
};
export const getNatureService=()=>{
    return  request.get('/overall/ep-nature');
};
export const getEducationService = (postData) => {
    return request.post('/all', postData).then(response => {
        return response.data;
    })

};

export const getSalaryByEducationService = () => {
    return request.get('/charts/salary-by-education');
};

export const getSalaryByExperienceService = () => {
    return request.get('/charts/salary-by-experience');
};

export const getCompanyService=(postData)=>{
    const params=new URLSearchParams()
    params.append('type',postData['type']);
    return  request.post('companydescription',params);
};

export const getDescriptionService=()=>{
    return  request.get('/getDescription');
};
export const getDomainService=()=>{
    return  request.get('/all/domain');
};
export const getResponseService=()=>{
    return  request.get('/all/response');
};


//---------新的绘图API（替换原有的/all接口）
export const getDrawSkillData = () => {
    return request.get('/draw/pie1').then(response => {
        return response.data;
    })
};

export const getDrawDivideData = () => {
    return request.get('/draw/pie2').then(response => {
        return response.data;
    })
};

export const getDrawAllData = () => {
    return request.get('/draw').then(response => {
        return response.data;
    })
};

//---------标签映射管理API
export const getTagMapping = () => {
    return request.get('/draw/mapping').then(response => {
        return response.data;
    })
};

export const addTagMapping = (type, tag, chineseName) => {
    const params = new URLSearchParams();
    params.append('type', type);
    params.append('tag', tag);
    params.append('chineseName', chineseName);
    return request.post('/draw/mapping', params).then(response => {
        return response.data;
    })
};



