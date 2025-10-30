<template>
  <footer class="app-footer">
    <div class="footer-container">
      <!-- Links Section -->
      <div class="footer-links">
        <div class="footer-col">
          <h4>产品服务</h4>
          <ul>
            <li><router-link to="/job-data">岗位浏览</router-link></li>
            <li><router-link to="/match">职业匹配</router-link></li>
            <li><router-link to="/employment">数据统计</router-link></li>
          </ul>
        </div>
        <div class="footer-col">
          <h4>用户帮助</h4>
          <ul>
            <li><router-link to="/legal/user-manual">使用手册</router-link></li>
            <li><router-link to="/legal/terms-of-service">使用协议</router-link></li>
            <li><router-link to="/legal/privacy-policy">隐私政策</router-link></li>
          </ul>
        </div>
      </div>

      <!-- Contact Section -->
      <div class="footer-contact">
        <h4>联系我们</h4>
        <p class="contact-info">开发团队：WHU-CareerMatch</p>
        <p class="contact-info">项目地址：<a href="https://gitee.com/Rnn123/whu-career_match" target="_blank" rel="noopener noreferrer">https://gitee.com/Rnn123/whu-career_match</a></p>
        <div class="social-media">
          <!-- Placeholders for social icons -->
          <a href="#" class="social-icon wechat"></a>
          <a href="#" class="social-icon weibo"></a>
        </div>
      </div>
    </div>
    <div class="footer-bottom">
      <p>&copy; 2025 WHU-CareerMatch </p>
    </div>
  </footer>
</template>

<style scoped>
.app-footer {
  background-color: #f8f9fa;
  color: #6c757d;
  padding: 40px 20px;
  border-top: 1px solid #e7e7e7;
  font-size: 14px;
}

.footer-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 20px; /*  Adds space between items when they wrap */
}

.footer-links {
  display: flex;
  flex-grow: 2; /* Adjust grow factor */
  justify-content: space-around;
  flex-wrap: wrap; /* Allow link columns to wrap */
  min-width: 300px; /* Minimum width before wrapping */
}

.footer-col {
  margin: 0 15px; /* Adjust margin */
  padding: 0 10px; /* Add padding for better spacing */
  min-width: 150px; /* Give columns a min-width */
}

.footer-col h4 {
  font-size: 16px;
  color: #343a40;
  margin-bottom: 15px;
  font-weight: 600;
}

.footer-col ul {
  list-style: none;
  padding: 0;
}

.footer-col ul li {
  margin-bottom: 10px;
}

.footer-col :deep(a) {
  color: #6c757d;
  text-decoration: none;
  transition: color 0.3s;
}

.footer-col :deep(a:hover) {
  color: #007bff;
  text-decoration: underline;
}

.footer-contact {
  flex-grow: 1;
  text-align: left; /* Default to left align */
  min-width: 280px;
  padding: 0 10px; /* Add padding */
}

.footer-contact h4 {
  font-size: 16px;
  color: #343a40;
  margin-bottom: 15px;
  font-weight: 600;
}

.contact-info {
  margin: 5px 0;
}

.contact-info a {
  color: #007bff;
  text-decoration: none;
}

.contact-info a:hover {
  text-decoration: underline;
}

.social-media {
  margin-top: 15px;
}

.social-icon {
  display: inline-block;
  width: 32px;
  height: 32px;
  margin-left: 10px;
  background-size: contain;
  opacity: 0.8;
  transition: opacity 0.3s;
  /* background-image properties should be set for wechat and weibo */
}
.social-icon.wechat {
  background-image: url('https://img.bosszhipin.com/static/file/2020/eld15kxfws1584955721111.png'); /* Example icon */
}
.social-icon.weibo {
    background-image: url('https://img.bosszhipin.com/static/file/2020/21l471dvf81584955720973.png'); /* Example icon */
}

.social-icon:hover {
  opacity: 1;
}

.footer-bottom {
  text-align: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e7e7e7;
  font-size: 12px; /* Slightly smaller font for copyright */
}

/* Media query for responsiveness */
@media (max-width: 768px) {
  .footer-container {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .footer-links {
    flex-direction: column;
    align-items: center;
    width: 100%;
  }

  .footer-col {
    margin-bottom: 20px;
    width: 100%;
  }
  
  .footer-contact {
    text-align: center;
    width: 100%;
  }
}
</style>
