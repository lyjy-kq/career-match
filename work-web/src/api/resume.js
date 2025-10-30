import axios from 'axios'
import { useTokenStore } from '@/stores/token'
import { ElMessage, ElMessageBox } from 'element-plus'

// 创建axios实例
const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const tokenStore = useTokenStore()
    if (tokenStore.token) {
      config.headers.Authorization = `Bearer ${tokenStore.token}`
    }
    return config
  },
  error => {
    console.error('请求错误：', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    console.error('响应错误：', error)
    return Promise.reject(error)
  }
)

// 获取简历信息
export function getResumeInfo() {
  return request({
    url: '/resume/info',
    method: 'get'
  })
}

// 保存简历信息
export function saveResume(data) {
  return request({
    url: '/resume/save',
    method: 'post',
    data
  })
}

// 删除简历
export function deleteResume() {
  return request({
    url: '/resume/delete',
    method: 'delete'
  })
}

// 更新简历头像
export function updateResumeAvatar(avatar) {
  return request({
    url: '/resume/updateAvatar',
    method: 'post',
    data: {
      avatar: avatar
    }
  })
}

// 上传简历文件进行OCR处理
export function uploadResumeForOcr(formData) {
  return request({
    url: '/resume/ocr-upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  });
}

// 生成LaTeX简历并导出PDF
export async function exportLatexResume(resumeData) {
  try {
    // 将简历数据转换为LaTeX格式
    const latexContent = generateLatexContent(resumeData);
    
    // 调用本地后端接口编译PDF
    const apiUrl = '/resume/compile-latex-local';
    try {
      const response = await request({
        url: apiUrl,
        method: 'post',
        responseType: 'arraybuffer',
        timeout: 60000, // 超时时间60秒
        data: { latex: latexContent, avatar: resumeData.avatar }
      });
      if (!response || !response.byteLength) {
        throw new Error('编译失败：未接收到有效的PDF数据');
      }
      // 下载编译好的PDF
      const pdfFileName = `${resumeData.name || '我的'}简历.pdf`;
      // 兼容axios: response.data，兼容fetch: response
      const pdfData = response.data ? response.data : response;
      console.log('PDF字节长度:', pdfData.byteLength);
      const pdfUrl = URL.createObjectURL(new Blob([pdfData], { type: 'application/pdf' }));
      const link = document.createElement('a');
      link.href = pdfUrl;
      link.download = pdfFileName;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      setTimeout(() => {
        URL.revokeObjectURL(pdfUrl);
      }, 100);
        return { success: true };
      } catch (compileError) {
      console.error('本地LaTeX编译失败:', compileError);
      // 编译失败，下载LaTeX源码
      const blob = new Blob([latexContent], { type: 'text/plain' });
      const texFileName = `${resumeData.name || '我的'}简历.tex`;
      const texUrl = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = texUrl;
        link.download = texFileName;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        setTimeout(() => {
          URL.revokeObjectURL(texUrl);
        }, 100);
        ElMessage({
        message: 'PDF编译失败，已下载LaTeX源文件。请用Overleaf等工具手动编译。',
          type: 'warning',
          duration: 7000,
          showClose: true
        });
      return { success: false, error: '本地编译失败，已下载LaTeX源文件' };
    }
  } catch (error) {
    console.error('导出LaTeX简历失败:', error);
    return { 
      success: false,
      error: error.message || '导出失败'
    };
  }
}

// 使用在线服务编译PDF（方案1：通过后端代理）
async function compilePdfOnline(latexContent) {
  // 使用本地编译方案（最优先）
  const apiUrl = '/resume/compile-latex-local';
  
  try {
    const response = await request({
      url: apiUrl,
      method: 'post',
      responseType: 'arraybuffer', // 重要：指定响应类型为arraybuffer，用于二进制数据
      data: {
        latex: latexContent
      }
    });
    
    if (!response || !response.byteLength) {
      throw new Error('编译失败：未接收到有效的PDF数据');
    }
    
    return response;
  } catch (localError) {
    console.error('本地LaTeX编译失败，尝试其他方法:', localError);
    
    // 尝试后端代理方法
    try {
      console.log('尝试使用后端代理方法...');
      const proxyUrl = '/resume/compile-latex';
      
      const proxyResponse = await request({
        url: proxyUrl,
        method: 'post',
        responseType: 'arraybuffer',
        data: {
          latex: latexContent
        }
      });
      
      if (!proxyResponse || !proxyResponse.byteLength) {
        throw new Error('编译失败：代理未返回有效PDF数据');
      }
      
      return proxyResponse;
    } catch (proxyError) {
      console.error('后端代理方法失败，尝试使用Vite代理:', proxyError);
      
      // 方案3：使用Vite开发代理（仅在开发环境有效）
      const formData = new FormData();
      formData.append('text', latexContent);
      
      const response = await fetch('/latex-compile/compile', {
        method: 'POST',
        body: formData,
      });
      
      if (!response.ok) {
        throw new Error(`编译失败: ${response.status} ${response.statusText}`);
      }
      
      return await response.arrayBuffer();
    }
  }
}

// 生成LaTeX内容
function generateLatexContent(resumeData) {
  // 准备替换模板中的变量
  const name = resumeData.name || '未填写姓名';
  const gender = resumeData.gender || '未填写';
  const age = resumeData.age ? `${resumeData.age}岁` : '未填写';
  const email = resumeData.email || 'example@mail.com';
  const phone = resumeData.phone || '未填写';
  const education = resumeData.education || '未填写';
  const school = resumeData.school || '武汉大学';
  const major = resumeData.major || '未填写';
  const graduationYear = resumeData.graduationYear || '未填写';
  const skills = formatTextForLatex(resumeData.skills || '未填写');
  const workExperience = formatTextForLatex(resumeData.workExperience || '无工作经验');
  const projectExperience = formatTextForLatex(resumeData.projectExperience || '无项目经验');
  const jobIntention = resumeData.jobIntention || '未填写';
  const selfDescription = formatTextForLatex(resumeData.selfDescription || '未填写');
  
  // 新增字段
  const expectedSalary = resumeData.expectedSalary || '面议';
  const certifications = formatTextForLatex(resumeData.certifications || '');
  const languages = formatTextForLatex(resumeData.languages || '');
  const preferredLocation = resumeData.preferredLocation || '不限';
  const socialLinks = formatTextForLatex(resumeData.socialLinks || '');
  const hobbies = formatTextForLatex(resumeData.hobbies || '');
  const availability = resumeData.availability || '面议';
  
  // 生成今天的日期
  const today = new Date();
  const dateString = `${today.getFullYear()}年${today.getMonth() + 1}月${today.getDate()}日`;
  
  // 头像路径仅允许本地相对路径，防止网络URL或Base64导致编译卡死
  const avatarPath = resumeData.avatar &&
    typeof resumeData.avatar === 'string' &&
    !/^https?:/.test(resumeData.avatar) &&
    !/^data:/.test(resumeData.avatar)
      ? resumeData.avatar
      : null;
  
  // LaTeX模板字符串，参考自resume_model
  return `\\documentclass[11pt]{article}
\\usepackage{xltxtra,xunicode}
\\usepackage{xeCJK}
\\usepackage{fontspec}
\\usepackage{graphicx}
\\usepackage{geometry}
\\usepackage{xcolor}
\\usepackage{fancyhdr}
\\usepackage{titlesec}
\\usepackage{hyperref}
\\geometry{a4paper, left=2cm, right=2cm, top=2.2cm, bottom=2.2cm}
\\definecolor{WHU_Blue}{RGB}{0, 37, 84}
\\setCJKmainfont[BoldFont={SimHei},ItalicFont={KaiTi}]{SimSun}
\\setmainfont{Times New Roman}
\\pagestyle{fancy}
\\fancyhf{}
\\renewcommand{\\headrulewidth}{0pt}
\\renewcommand{\\footrulewidth}{0.4pt}
\\fancyfoot[C]{\\thepage}
\\fancyfoot[L]{${name}的个人简历}
\\fancyfoot[R]{制作日期：${dateString}}
\\titleformat{\\section}{\\Large\\bfseries\\color{WHU_Blue}}{}{0em}{}[\\titlerule]
\\titlespacing{\\section}{0pt}{*2}{*1.5}
\\setlength{\\parindent}{0pt}
\\linespread{1.15}

\\begin{document}

% 头像左侧，信息右侧
\\noindent
\\begin{minipage}[c]{0.22\\textwidth}
  \\centering
  \\IfFileExists{images/avatar.png}{
    \\includegraphics[width=3.5cm,height=4.5cm,keepaspectratio]{images/avatar.png}
  }{}
\\end{minipage}%
\\hfill
\\begin{minipage}[c]{0.76\\textwidth}
  {\\LARGE \\textbf{${name}}}\\\\[6pt]
  ${gender} | ${age} | ${education}\\\\[2pt]
  \\textbf{专业：}${major} \\quad \\textbf{学校：}${school}\\\\[2pt]
  \\textbf{邮箱：}\\href{mailto:${email}}{${email}} \\quad \\textbf{电话：}${phone}
\\end{minipage}

\\vspace{1em}
\\hrule
\\vspace{1em}

\\section{求职意向}
\\textbf{职位:} ${jobIntention} \\
\\textbf{期望薪资:} ${expectedSalary} \\quad \\textbf{工作地点:} ${preferredLocation} \\quad \\textbf{到岗时间:} ${availability}

\\section{教育背景}
\\textbf{学校:} ${school} \\quad \\textbf{学历:} ${education} \\quad \\textbf{专业:} ${major} \\quad \\textbf{毕业年份:} ${graduationYear}

\\section{工作经历}
${workExperience}

\\section{项目经验}
${projectExperience}

\\section{专业技能}
${skills}

${certifications ? `\\section{证书与荣誉}\n${certifications}\n` : ''}
${languages ? `\\section{语言能力}\n${languages}\n` : ''}
${(socialLinks || hobbies) ? `\\section{其他信息}\n` : ''}
${socialLinks ? `\\textbf{社交链接：}\\\\${socialLinks}\\\\\\vspace{2mm}\n` : ''}
${hobbies ? `\\textbf{兴趣爱好：}\\\\${hobbies}\n` : ''}

\\section{自我评价}
${selfDescription}

\\vspace{0.5cm}
\\begin{center}
\\small
{\\color{WHU_Blue}武汉大学 - 职业匹配系统生成}
\\end{center}

\\end{document}`
}

// 格式化文本以适应LaTeX
function formatTextForLatex(text) {
  if (!text) return '';
  
  // 替换特殊字符
  return text
    .replace(/\\/g, '\\textbackslash ')
    .replace(/&/g, '\\&')
    .replace(/%/g, '\\%')
    .replace(/\$/g, '\\$')
    .replace(/#/g, '\\#')
    .replace(/_/g, '\\_')
    .replace(/\{/g, '\\{')
    .replace(/\}/g, '\\}')
    .replace(/~/g, '\\textasciitilde ')
    .replace(/\^/g, '\\textasciicircum ')
    .replace(/\n/g, '\\\\\n'); // 换行符转换为LaTeX换行符
}

/**
 * 编译LaTeX简历（本地）
 * @param {string} latexContent 
 * @returns 
 */
export function compileLatexResume(latexContent, avatar) {
  return request({
    url: '/resume/compile-latex-local',
    method: 'post',
    responseType: 'blob', // 期待二进制数据
    data: {
      latex: latexContent,
      avatar: avatar
    }
  });
}

/**
 * 导出LaTeX源码
 * @param {*} latexContent 
 * @returns 
 */
export function exportLatexSource(latexContent) {
    // 1. 创建一个文本类型的 Blob 对象，内容为 latexContent
    const blob = new Blob([latexContent], { type: 'text/plain;charset=utf-8' });

    // 2. 创建一个 a 标签用于下载
    const link = document.createElement('a');

    // 3. 生成一个指向 Blob 的临时链接
    link.href = URL.createObjectURL(blob);

    // 4. 设置下载的文件名
    link.download = 'resume.tex';

    // 5. 触发点击，开始下载
    link.click();

    // 6. 释放临时链接资源，防止内存泄漏
    URL.revokeObjectURL(link.href);
} 