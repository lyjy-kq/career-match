<template>
  <div class="legal-page-container">
    <div class="legal-content">
      <h1>WHU-CareerMatch 使用手册</h1>
      <p class="last-updated">最后更新日期：2025年7月2日</p>

      <section>
        <h2>1. 欢迎使用 WHU-CareerMatch</h2>
        <p>
          欢迎您！WHU-CareerMatch 是一个专为计算机及相关专业大学生设计的职业匹配与数据分析平台。我们致力于通过大数据分析，帮助您精准定位职业方向，发现理想工作机会。
        </p>
      </section>

      <section>
        <h2>2. 核心功能</h2>
        <p><strong>岗位浏览：</strong> 在此模块，您可以浏览来自全国各地的海量计算机行业招聘信息，并通过多种筛选条件（如城市、技术栈、公司规模）找到心仪的岗位。</p>
        <p><strong>职业匹配：</strong> 这是我们的核心功能。通过上传您的简历或手动填写个人信息（教育背景、项目经历、技能掌握等），我们的智能算法将为您分析并推荐匹配度最高的职位，助您一臂之力。</p>
        <p><strong>数据统计：</strong> 我们为您提供了丰富的行业数据洞察，包括不同城市的技术需求、薪资水平分布、热门职位趋势等，帮助您在求职路上做出更明智的决策。</p>
      </section>
      
      <section>
        <h2>3. 如何进行职业匹配</h2>
        <ol>
          <li><strong>注册与登录：</strong> 首先，您需要注册一个账户并登录到平台。</li>
          <li><strong>完善个人资料：</strong> 点击"我的简历"页面，我们强烈建议您尽可能详细地填写您的教育背景、项目经验、掌握的编程语言和技术工具等信息。信息越完善，匹配结果越精准。</li>
          <li><strong>开始匹配：</strong> 进入"职业匹配"页面，系统将根据您的个人资料自动为您筛选并展示最适合您的职位列表，并给出匹配度得分。</li>
          <li><strong>查看与投递：</strong> 您可以点击感兴趣的职位查看详细信息，并通过我们提供的链接直接跳转到原始招聘页面进行投递。</li>
        </ol>
      </section>

      <section>
        <h2>4. 常见问题 (FAQ)</h2>
        <p><strong>Q: 我的信息安全吗？</strong></p>
        <p>A: 我们非常重视您的隐私安全。您的所有信息都将经过加密处理，并且我们绝不会在未经您授权的情况下将您的个人信息泄露给任何第三方。详情请参阅我们的《隐私政策》。</p>
        <p><strong>Q: 匹配结果不理想怎么办？</strong></p>
        <p>A: 如果您觉得匹配结果不理想，建议您返回并更新您的个人简历信息，特别是项目经历和技能标签部分。算法的精度高度依赖于您提供的信息的质量。</p>
      </section>

      <section>
        <h2>5. 联系我们</h2>
        <p>
          如果您在使用过程中遇到任何问题或有任何建议，欢迎随时通过页脚的"联系开发人员"与我们取得联系。感谢您的使用与支持！
        </p>
      </section>
    </div>
  </div>
</template>

<script setup>
// No script logic needed for this static page
</script>

<style scoped>
.legal-page-container {
  padding: 20px 40px;
  background-color: #ffffff;
  max-width: 900px;
  margin: 20px auto;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border-radius: 8px;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.legal-content {
  line-height: 1.8;
  color: #333;
}

h1 {
  text-align: center;
  margin-bottom: 10px;
  color: #2c3e50;
  font-size: 2em;
}

.last-updated {
  text-align: center;
  color: #999;
  font-size: 0.9em;
  margin-bottom: 30px;
}

h2 {
  font-size: 1.5em;
  color: #34495e;
  border-bottom: 2px solid #e0e0e0;
  padding-bottom: 5px;
  margin-top: 30px;
  margin-bottom: 15px;
}

p, li {
  margin-bottom: 10px;
  text-align: justify;
}

strong {
  color: #2980b9;
}

ol {
  padding-left: 20px;
}
</style> 