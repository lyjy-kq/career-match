// DeepSeek API 配置和调用
import request from '@/tool/request.js';

let DEEPSEEK_API_KEY = "sk-c0f7f09b1ee045569b67666da4662985"; // 请替换为实际的API密钥
const DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions";

// 使用 DeepSeek 处理简历文本
export const processResumeWithDeepSeek = async (text) => {
  try {
    const response = await fetch(DEEPSEEK_API_URL, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${DEEPSEEK_API_KEY}`
      },
      body: JSON.stringify({
        model: "deepseek-chat",
        messages: [
          {
            "role": "system",
            "content": "你是一个专业的简历分析助手。请从用户提供的简历文本中提取并整理工作经历和技能信息，去除无用信息，保留关键的工作经验、技能、项目经历等。请以清晰的格式输出，分点输出并换行（比如：1. 工作经历：xxx；2. 技能：xxx；3. 项目经历：xxx 4。自我描述：xxx）小点只能以换行分割。如果用户提供的简历文本中没有工作经历和技能信息，则输出\"请输入有效信息\"。"
          },
          {
            "role": "user",
            "content": `请处理以下简历文本，提取工作经历和技能信息：\n\n${text}`
          }
        ],
        temperature: 0.3,
        max_tokens: 2000
      })
    });

    if (!response.ok) {
      throw new Error(`API请求失败: ${response.status}`);
    }

    const data = await response.json();
    return data.choices[0].message.content;
    
  } catch (error) {
    console.error('DeepSeek API 调用失败:', error);
    // 如果 API 调用失败，返回原始文本
    return text;
  }
};

// 更新 API 密钥
export const updateDeepSeekApiKey = (newApiKey) => {
  DEEPSEEK_API_KEY = newApiKey;
};

// 使用 DeepSeek 生成专属简历
export const generateCustomResume = async (resumeData) => {
  try {
    // 将简历数据转换为文本描述
    const resumeText = `
姓名: ${resumeData.name || '未填写'}
性别: ${resumeData.gender || '未填写'}
年龄: ${resumeData.age || '未填写'}
电话: ${resumeData.phone || '未填写'}
邮箱: ${resumeData.email || '未填写'}
求职意向: ${resumeData.jobIntention || '未填写'}
教育背景: 
  学历: ${resumeData.education || '未填写'}
  学校: ${resumeData.school || '未填写'}
  专业: ${resumeData.major || '未填写'}
工作经验: ${resumeData.workExperience || '未填写'}
专业技能: ${resumeData.skills || '未填写'}
项目经验: ${resumeData.projectExperience || '未填写'}
自我描述: ${resumeData.selfDescription || '未填写'}
`;

    const response = await fetch(DEEPSEEK_API_URL, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${DEEPSEEK_API_KEY}`
      },
      body: JSON.stringify({
        model: "deepseek-chat",
        messages: [
          {
            "role": "system",
            "content": "你是一名顶级的简历优化专家。请根据用户提供的简历信息，进行深度润色和扩写，突出个人优势和成就，使内容更具吸引力和说服力。每一项内容都要有亮点、有细节、有数据支撑（如有），用简洁、专业、有逻辑的语言表达，避免重复和模板化。请用互联网/软件开发行业的标准优化内容。请严格按照以下JSON格式返回，不要有任何额外文本：\n{\n  \"jobIntention\": \"优化后的求职意向，突出目标岗位和发展方向\",\n  \"workExperience\": \"优化后的工作经历，突出个人贡献和成果，量化数据\",\n  \"skills\": \"优化后的专业技能，突出与岗位相关的技能和熟练度\",\n  \"projectExperience\": \"优化后的项目经验，简明扼要描述项目背景、角色、技术和成果\",\n  \"selfDescription\": \"优化后的自我描述，突出软实力和个性化优势\"\n}"
          },
          {
            "role": "user",
            "content": `请根据以下信息，为我生成一份专业的简历，突出我的优势和专长，并按照要求的JSON格式返回，请使用中文回答：\n\n${resumeText}`
          }
        ],
        temperature: 0.7,
        max_tokens: 3000
      })
    });

    if (!response.ok) {
      throw new Error(`API请求失败: ${response.status}`);
    }

    const data = await response.json();
    const content = data.choices[0].message.content;
    console.log('API原始返回内容:', content); // 调试日志
    
    // 提取JSON部分
    try {
      const jsonMatch = content.match(/```json\n([\s\S]*)\n```/) || content.match(/```[\s\S]*?\n([\s\S]*?)\n```/) || content.match(/({[\s\S]*})/);
      let jsonData;
      if (jsonMatch && jsonMatch[1]) {
        jsonData = JSON.parse(jsonMatch[1].trim());
      } else {
        // 容错：尝试只取第一个{到最后一个}之间的内容
        const first = content.indexOf('{');
        const last = content.lastIndexOf('}');
        if (first !== -1 && last !== -1 && last > first) {
          const possibleJson = content.substring(first, last + 1);
          jsonData = JSON.parse(possibleJson);
      } else {
        jsonData = JSON.parse(content);
        }
      }
      return jsonData;
    } catch (jsonError) {
      console.error('JSON解析失败，原始内容:', content);
      return {
        rawContent: content,
        error: "未能解析为JSON格式"
      };
    }
    
  } catch (error) {
    console.error('DeepSeek API 简历生成失败:', error);
    throw new Error('AI简历生成失败，请稍后重试');
  }
};

// 独立的上传优化API，根据用户要求优化prompt
export const uploadOptimizeResumeWithDeepSeek = async (resumeData) => {
  try {
    let resumeText = '';
    if (resumeData.analyzedText) {
      resumeText = `本次优化基于AI分析的简历内容：\n${resumeData.analyzedText}`;
    } else {
      resumeText = `\n姓名: ${resumeData.name || '未填写'}\n性别: ${resumeData.gender || '未填写'}\n年龄: ${resumeData.age || '未填写'}\n电话: ${resumeData.phone || '未填写'}\n邮箱: ${resumeData.email || '未填写'}\n求职意向: ${resumeData.jobIntention || '未填写'}\n教育背景: \n  学历: ${resumeData.education || '未填写'}\n  学校: ${resumeData.school || '未填写'}\n  专业: ${resumeData.major || '未填写'}\n工作经验: ${resumeData.workExperience || '未填写'}\n专业技能: ${resumeData.skills || '未填写'}\n项目经验: ${resumeData.projectExperience || '未填写'}\n自我描述: ${resumeData.selfDescription || '未填写'}\n`;
    }

    const response = await fetch(DEEPSEEK_API_URL, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${DEEPSEEK_API_KEY}`
      },
      body: JSON.stringify({
        model: "deepseek-chat",
        messages: [
          {
            "role": "system",
            "content": "你是一名专业的简历分析专家。请从用户提供的简历文本中，智能识别并准确提取各个单项信息，尤其是基本信息（姓名、性别、手机号、邮箱、年龄）和教育信息（最高学历、学校、专业、毕业年份），即使这些信息没有标准格式，也要尽量理解并提取出来。其余单项同理。所有字段都必须输出，即使未找到内容也要输出空字符串。不要扩写与美化1-7项，8-10项请优化。输出严格JSON格式，不要有多余文本。"
          },
          {
            "role": "user",
            "content": `请根据以下简历内容，智能识别并提取所有单项信息，尤其是基本信息和教育信息，即使格式不标准也要尽量理解并提取。所有字段都必须输出，即使未找到内容也要输出空字符串。1-7项保持原样，8-10项优化。请严格按照以下JSON格式返回，不要有任何额外文本：\n\n{\n  \"name\": \"姓名\",\n  \"gender\": \"性别\",\n  \"phone\": \"手机号\",\n  \"email\": \"邮箱\",\n  \"age\": \"年龄\",\n  \"education\": \"最高学历\",\n  \"school\": \"学校\",\n  \"major\": \"专业\",\n  \"graduationYear\": \"毕业年份\",\n  \"certifications\": \"证书与荣誉\",\n  \"languages\": \"语言能力\",\n  \"socialLinks\": \"社交链接\",\n  \"hobbies\": \"兴趣爱好\",\n  \"jobIntention\": \"求职意向\",\n  \"expectedSalary\": \"期望薪资\",\n  \"preferredLocation\": \"工作地点\",\n  \"availability\": \"到岗时间\",\n  \"workExperience\": \"工作经验\",\n  \"skills\": \"优化后的专项技能\",\n  \"projectExperience\": \"优化后的项目经验\",\n  \"selfDescription\": \"优化后的自我描述\"\n}\n\n简历内容如下：\n${resumeText}`
          }
        ],
        temperature: 0.3,
        max_tokens: 4000
      })
    });

    if (!response.ok) {
      throw new Error(`API请求失败: ${response.status}`);
    }

    const data = await response.json();
    const content = data.choices[0].message.content;
    console.log('AI原始返回内容:', content); // 调试日志
    // 提取JSON部分
    try {
      const jsonMatch = content.match(/```json\n([\s\S]*)\n```/) || content.match(/```[\s\S]*?\n([\s\S]*?)\n```/) || content.match(/({[\s\S]*})/);
      let jsonData;
      if (jsonMatch && jsonMatch[1]) {
        jsonData = JSON.parse(jsonMatch[1].trim());
      } else {
        // 容错：尝试只取第一个{到最后一个}之间的内容
        const first = content.indexOf('{');
        const last = content.lastIndexOf('}');
        if (first !== -1 && last !== -1 && last > first) {
          const possibleJson = content.substring(first, last + 1);
          jsonData = JSON.parse(possibleJson);
        } else {
          jsonData = JSON.parse(content);
        }
      }
      return jsonData;
    } catch (jsonError) {
      console.error('JSON解析失败，原始内容:', content);
      return {
        rawContent: content,
        error: "未能解析为JSON格式"
      };
    }
  } catch (error) {
    return { error: 'AI简历上传优化失败，请稍后重试' };
  }
};

// 使用DeepSeek将LaTeX源码转换为PDF
export const convertLatexToPdf = async (latexContent) => {
  try {
    console.log('开始调用AI将LaTeX转换为PDF...');
    const response = await fetch(DEEPSEEK_API_URL, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${DEEPSEEK_API_KEY}`
      },
      body: JSON.stringify({
        model: "deepseek-reasoning-8b",
        messages: [
          {
            "role": "system",
            "content": "你是一个专业的LaTeX编译助手，你可以将LaTeX代码编译为PDF并返回。请将提供的LaTeX代码编译成PDF，并以Base64格式返回PDF内容，格式为：\n```base64\n{编译后的PDF的Base64编码字符串}\n```\n请勿添加任何额外解释，只返回Base64编码。"
          },
          {
            "role": "user",
            "content": `请将以下LaTeX代码编译为PDF并返回Base64编码：\n\n${latexContent}`
          }
        ],
        temperature: 0.1,
        max_tokens: 10000
      })
    });

    if (!response.ok) {
      throw new Error(`API请求失败: ${response.status}`);
    }

    const data = await response.json();
    const content = data.choices[0].message.content;
    console.log('API返回PDF转换结果'); // 调试日志
    
    // 提取Base64部分
    try {
      const base64Match = content.match(/```base64\n([\s\S]*)\n```/) || content.match(/```\n([\s\S]*)\n```/);
      let base64Data;
      
      if (base64Match && base64Match[1]) {
        base64Data = base64Match[1].trim();
      } else if (content.startsWith("JVBERi")) {
        // 直接返回了Base64（以PDF文件头开始）
        base64Data = content.trim();
      } else {
        throw new Error('未找到有效的Base64编码');
      }
      
      // 检查base64数据是否有效
      if (!base64Data || base64Data.length < 100) {
        throw new Error('Base64数据无效或太短');
      }
      
      // 将Base64转换为ArrayBuffer
      const binaryString = window.atob(base64Data);
      const bytes = new Uint8Array(binaryString.length);
      for (let i = 0; i < binaryString.length; i++) {
        bytes[i] = binaryString.charCodeAt(i);
      }
      
      return bytes.buffer;
    } catch (parseError) {
      console.error('PDF数据解析失败:', parseError);
      throw new Error('PDF数据解析失败');
    }
  } catch (error) {
    console.error('AI转换PDF失败:', error);
    throw new Error('AI转换PDF失败，请尝试其他方法');
  }
};

// 新增：分析求职者与岗位差距
export const analyzeJobAndResume = (data) => {
  return request.post('/api/deepseek/analyze', data);
};