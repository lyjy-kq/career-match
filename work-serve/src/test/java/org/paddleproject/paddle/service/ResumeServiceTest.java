//package org.paddleproject.paddle.service;
//
//// 导入JUnit 5测试框架相关类
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//// 导入Mockito测试框架相关类
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//// 导入项目实体类
//import org.paddleproject.paddle.entity.Resume;
//import org.paddleproject.paddle.entity.User;
//import org.paddleproject.paddle.entity.JobInfo;
//// 导入数据访问层接口
//import org.paddleproject.paddle.mapper.ResumeMapper;
//import org.paddleproject.paddle.mapper.UserMapper;
//// 导入服务实现类
//import org.paddleproject.paddle.service.impl.ResumeServiceImpl;
//
//// 导入Java时间处理类
//import java.time.LocalDateTime;
//// 导入Java集合类
//import java.util.Arrays;
//import java.util.Date;
//import java.util.List;
//
//// 导入JUnit断言方法
//import static org.junit.jupiter.api.Assertions.*;
//// 导入Mockito静态方法
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
///**
// * 简历服务测试类
// * 使用JUnit 5和Mockito框架测试ResumeServiceImpl类的各种功能
// * 包括简历的增删改查、头像更新、职位列表获取等功能的测试
// * 主要测试数据访问层的交互和业务逻辑的正确性
// */
//@ExtendWith(MockitoExtension.class)
//class ResumeServiceTest {
//
//    /**
//     * 模拟简历数据访问层接口
//     * 用于模拟数据库操作，避免真实数据库依赖
//     */
//    @Mock
//    private ResumeMapper resumeMapper;
//
//    /**
//     * 模拟用户数据访问层接口
//     * 用于模拟用户相关的数据库操作
//     */
//    @Mock
//    private UserMapper userMapper;
//
//    /**
//     * 被测试的简历服务实现类
//     * Mockito会自动将模拟的对象注入到这个服务中
//     */
//    @InjectMocks
//    private ResumeServiceImpl resumeService;
//
//    /**
//     * 测试用的简历对象
//     * 包含完整的简历信息，用于各种测试场景
//     */
//    private Resume testResume;
//
//    /**
//     * 测试用的用户对象
//     * 包含完整的用户信息，用于关联测试
//     */
//    private User testUser;
//
//    /**
//     * 测试前的准备工作
//     * 在每个测试方法执行前都会调用此方法
//     * 用于初始化测试数据和设置基础配置
//     */
//    @BeforeEach
//    void setUp() {
//        // 创建测试用的用户对象
//        testUser = new User();
//        testUser.setUserId(1);                    // 设置用户ID
//        testUser.setUsername("testuser");         // 设置用户名
//        testUser.setAccountName("Test User");     // 设置账户名称
//        testUser.setEmail("test@example.com");    // 设置邮箱
//        testUser.setPhone("13800138001");         // 设置手机号
//        testUser.setStatus(1);                    // 设置用户状态（1表示正常）
//        testUser.setCreateTime(LocalDateTime.now()); // 设置创建时间
//
//        // 创建测试用的简历对象
//        testResume = new Resume();
//        testResume.setResumeId(1);                    // 设置简历ID
//        testResume.setUserId(1);                      // 设置用户ID
//        testResume.setName("张三");                    // 设置姓名
//        testResume.setGender("男");                    // 设置性别
//        testResume.setPhone("13800138001");           // 设置手机号
//        testResume.setEmail("test@example.com");      // 设置邮箱
//        testResume.setAge(25);                        // 设置年龄
//        testResume.setEducation("本科");               // 设置学历
//        testResume.setSchool("武汉大学");              // 设置学校
//        testResume.setMajor("计算机科学与技术");        // 设置专业
//        testResume.setWorkExperience("3年Java开发经验"); // 设置工作经验
//        testResume.setSkills("Java, Spring Boot, MySQL"); // 设置技能
//        testResume.setProjectExperience("电商平台开发");   // 设置项目经验
//        testResume.setSelfDescription("热爱编程，有良好的团队协作能力"); // 设置自我描述
//        testResume.setJobIntention("Java开发工程师");     // 设置求职意向
//        testResume.setExpectedSalary("15k-20k");        // 设置期望薪资
//        testResume.setCertifications("Java认证");        // 设置证书
//        testResume.setLanguages("英语四级");             // 设置语言能力
//        testResume.setPreferredLocation("武汉");         // 设置期望工作地点
//        testResume.setSocialLinks("GitHub: github.com/test"); // 设置社交链接
//        testResume.setHobbies("编程、阅读");              // 设置兴趣爱好
//        testResume.setGraduationYear("2020");           // 设置毕业年份
//        testResume.setAvailability("随时到岗");          // 设置到岗时间
//        testResume.setAvatar("avatar.jpg");             // 设置头像
//        testResume.setCity("武汉");                     // 设置城市
//        testResume.setCreateTime(new Date());           // 设置创建时间
//        testResume.setUpdateTime(new Date());           // 设置更新时间
//    }
//
//    /**
//     * 测试根据用户ID获取简历功能 - 成功场景
//     * 验证能够成功获取指定用户的简历信息
//     */
//    @Test
//    void testGetResumeByUserId_Success() {
//        // Given - 准备测试数据和模拟行为
//        Integer userId = 1; // 设置要查询的用户ID
//        when(resumeMapper.getResumeByUserId(userId)).thenReturn(testResume); // 模拟数据库返回测试简历
//
//        // When - 执行被测试的方法
//        Resume result = resumeService.getResumeByUserId(userId);
//
//        // Then - 验证结果和调用
//        assertNotNull(result);  // 验证返回结果不为空
//        assertEquals(testResume.getResumeId(), result.getResumeId()); // 验证简历ID正确
//        assertEquals(testResume.getUserId(), result.getUserId());     // 验证用户ID正确
//        verify(resumeMapper, times(1)).getResumeByUserId(userId);     // 验证调用了数据访问层方法
//    }
//
//    /**
//     * 测试根据用户ID获取简历功能 - 简历不存在场景
//     * 验证当用户没有简历时，返回null
//     */
//    @Test
//    void testGetResumeByUserId_NotFound() {
//        // Given - 准备测试数据，模拟简历不存在
//        Integer userId = 999; // 设置一个不存在的用户ID
//        when(resumeMapper.getResumeByUserId(userId)).thenReturn(null); // 模拟数据库返回null
//
//        // When - 执行被测试的方法
//        Resume result = resumeService.getResumeByUserId(userId);
//
//        // Then - 验证结果
//        assertNull(result); // 验证返回null，表示简历不存在
//        verify(resumeMapper, times(1)).getResumeByUserId(userId); // 验证调用了数据访问层方法
//    }
//
//    /**
//     * 测试根据用户ID获取简历功能 - 异常场景
//     * 验证当数据库操作出现异常时，能够正确处理并返回null
//     */
//    @Test
//    void testGetResumeByUserId_Exception() {
//        // Given - 准备测试数据，模拟数据库异常
//        Integer userId = 1; // 设置用户ID
//        when(resumeMapper.getResumeByUserId(userId)).thenThrow(new RuntimeException("Database error")); // 模拟数据库异常
//
//        // When - 执行被测试的方法
//        Resume result = resumeService.getResumeByUserId(userId);
//
//        // Then - 验证结果
//        assertNull(result); // 验证返回null，表示异常处理正确
//        verify(resumeMapper, times(1)).getResumeByUserId(userId); // 验证调用了数据访问层方法
//    }
//
//    /**
//     * 测试创建简历功能 - 成功场景
//     * 验证能够成功创建新的简历
//     */
//    @Test
//    void testCreateResume_Success() {
//        // Given - 准备测试数据和模拟行为
//        when(resumeMapper.insertResume(any(Resume.class))).thenReturn(1); // 模拟数据库插入成功，返回影响行数1
//
//        // When - 执行被测试的方法
//        boolean result = resumeService.createResume(testResume);
//
//        // Then - 验证结果和调用
//        assertTrue(result); // 验证返回true，表示创建成功
//        verify(resumeMapper, times(1)).insertResume(testResume); // 验证调用了数据访问层插入方法
//    }
//
//    /**
//     * 测试创建简历功能 - 插入失败场景
//     * 验证当数据库插入失败时，返回false
//     */
//    @Test
//    void testCreateResume_InsertFailed() {
//        // Given - 准备测试数据，模拟数据库插入失败
//        when(resumeMapper.insertResume(any(Resume.class))).thenReturn(0); // 模拟数据库插入失败，返回影响行数0
//
//        // When - 执行被测试的方法
//        boolean result = resumeService.createResume(testResume);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证返回false，表示创建失败
//        verify(resumeMapper, times(1)).insertResume(testResume); // 验证调用了数据访问层插入方法
//    }
//
//    /**
//     * 测试创建简历功能 - 异常场景
//     * 验证当数据库操作出现异常时，能够正确处理并返回false
//     */
//    @Test
//    void testCreateResume_Exception() {
//        // Given - 准备测试数据，模拟数据库异常
//        when(resumeMapper.insertResume(any(Resume.class))).thenThrow(new RuntimeException("Database error")); // 模拟数据库异常
//
//        // When - 执行被测试的方法
//        boolean result = resumeService.createResume(testResume);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证返回false，表示异常处理正确
//        verify(resumeMapper, times(1)).insertResume(testResume); // 验证调用了数据访问层插入方法
//    }
//
//    /**
//     * 测试更新简历功能 - 成功场景
//     * 验证能够成功更新现有简历信息
//     */
//    @Test
//    void testUpdateResume_Success() {
//        // Given - 准备测试数据和模拟行为
//        when(resumeMapper.updateResume(any(Resume.class))).thenReturn(1); // 模拟数据库更新成功，返回影响行数1
//
//        // When - 执行被测试的方法
//        boolean result = resumeService.updateResume(testResume);
//
//        // Then - 验证结果和调用
//        assertTrue(result); // 验证返回true，表示更新成功
//        verify(resumeMapper, times(1)).updateResume(testResume); // 验证调用了数据访问层更新方法
//    }
//
//    /**
//     * 测试更新简历功能 - 更新失败场景
//     * 验证当数据库更新失败时，返回false
//     */
//    @Test
//    void testUpdateResume_UpdateFailed() {
//        // Given - 准备测试数据，模拟数据库更新失败
//        when(resumeMapper.updateResume(any(Resume.class))).thenReturn(0); // 模拟数据库更新失败，返回影响行数0
//
//        // When - 执行被测试的方法
//        boolean result = resumeService.updateResume(testResume);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证返回false，表示更新失败
//        verify(resumeMapper, times(1)).updateResume(testResume); // 验证调用了数据访问层更新方法
//    }
//
//    /**
//     * 测试更新简历功能 - 异常场景
//     * 验证当数据库操作出现异常时，能够正确处理并返回false
//     */
//    @Test
//    void testUpdateResume_Exception() {
//        // Given - 准备测试数据，模拟数据库异常
//        when(resumeMapper.updateResume(any(Resume.class))).thenThrow(new RuntimeException("Database error")); // 模拟数据库异常
//
//        // When - 执行被测试的方法
//        boolean result = resumeService.updateResume(testResume);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证返回false，表示异常处理正确
//        verify(resumeMapper, times(1)).updateResume(testResume); // 验证调用了数据访问层更新方法
//    }
//
//    /**
//     * 测试删除简历功能 - 成功场景
//     * 验证能够成功删除指定用户的简历
//     */
//    @Test
//    void testDeleteResume_Success() {
//        // Given - 准备测试数据和模拟行为
//        Integer userId = 1; // 设置要删除简历的用户ID
//        when(resumeMapper.deleteResumeByUserId(userId)).thenReturn(1); // 模拟数据库删除成功，返回影响行数1
//
//        // When - 执行被测试的方法
//        boolean result = resumeService.deleteResume(userId);
//
//        // Then - 验证结果和调用
//        assertTrue(result); // 验证返回true，表示删除成功
//        verify(resumeMapper, times(1)).deleteResumeByUserId(userId); // 验证调用了数据访问层删除方法
//    }
//
//    /**
//     * 测试删除简历功能 - 删除失败场景
//     * 验证当数据库删除失败时，返回false
//     */
//    @Test
//    void testDeleteResume_DeleteFailed() {
//        // Given - 准备测试数据，模拟数据库删除失败
//        Integer userId = 1; // 设置要删除简历的用户ID
//        when(resumeMapper.deleteResumeByUserId(userId)).thenReturn(0); // 模拟数据库删除失败，返回影响行数0
//
//        // When - 执行被测试的方法
//        boolean result = resumeService.deleteResume(userId);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证返回false，表示删除失败
//        verify(resumeMapper, times(1)).deleteResumeByUserId(userId); // 验证调用了数据访问层删除方法
//    }
//
//    /**
//     * 测试删除简历功能 - 异常场景
//     * 验证当数据库操作出现异常时，能够正确处理并返回false
//     */
//    @Test
//    void testDeleteResume_Exception() {
//        // Given - 准备测试数据，模拟数据库异常
//        Integer userId = 1; // 设置要删除简历的用户ID
//        when(resumeMapper.deleteResumeByUserId(userId)).thenThrow(new RuntimeException("Database error")); // 模拟数据库异常
//
//        // When - 执行被测试的方法
//        boolean result = resumeService.deleteResume(userId);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证返回false，表示异常处理正确
//        verify(resumeMapper, times(1)).deleteResumeByUserId(userId); // 验证调用了数据访问层删除方法
//    }
//
//    /**
//     * 测试更新头像功能 - 成功场景
//     * 验证能够成功更新用户的头像信息
//     */
//    @Test
//    void testUpdateAvatar_Success() {
//        // Given - 准备测试数据和模拟行为
//        Integer userId = 1; // 设置要更新头像的用户ID
//        String avatar = "new_avatar.jpg"; // 设置新的头像文件名
//        when(resumeMapper.updateAvatar(userId, avatar)).thenReturn(1); // 模拟数据库更新成功，返回影响行数1
//
//        // When - 执行被测试的方法
//        boolean result = resumeService.updateAvatar(userId, avatar);
//
//        // Then - 验证结果和调用
//        assertTrue(result); // 验证返回true，表示头像更新成功
//        verify(resumeMapper, times(1)).updateAvatar(userId, avatar); // 验证调用了数据访问层头像更新方法
//    }
//
//    /**
//     * 测试更新头像功能 - 更新失败场景
//     * 验证当数据库头像更新失败时，返回false
//     */
//    @Test
//    void testUpdateAvatar_UpdateFailed() {
//        // Given - 准备测试数据，模拟数据库头像更新失败
//        Integer userId = 1; // 设置要更新头像的用户ID
//        String avatar = "new_avatar.jpg"; // 设置新的头像文件名
//        when(resumeMapper.updateAvatar(userId, avatar)).thenReturn(0); // 模拟数据库更新失败，返回影响行数0
//
//        // When - 执行被测试的方法
//        boolean result = resumeService.updateAvatar(userId, avatar);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证返回false，表示头像更新失败
//        verify(resumeMapper, times(1)).updateAvatar(userId, avatar); // 验证调用了数据访问层头像更新方法
//    }
//
//    /**
//     * 测试更新头像功能 - 异常场景
//     * 验证当数据库操作出现异常时，能够正确处理并返回false
//     */
//    @Test
//    void testUpdateAvatar_Exception() {
//        // Given - 准备测试数据，模拟数据库异常
//        Integer userId = 1; // 设置要更新头像的用户ID
//        String avatar = "new_avatar.jpg"; // 设置新的头像文件名
//        when(resumeMapper.updateAvatar(userId, avatar)).thenThrow(new RuntimeException("Database error")); // 模拟数据库异常
//
//        // When - 执行被测试的方法
//        boolean result = resumeService.updateAvatar(userId, avatar);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证返回false，表示异常处理正确
//        verify(resumeMapper, times(1)).updateAvatar(userId, avatar); // 验证调用了数据访问层头像更新方法
//    }
//
//    /**
//     * 测试获取职位列表功能 - 成功场景
//     * 验证能够根据各种筛选条件成功获取职位列表
//     */
//    @Test
//    void testGetJobList_Success() {
//        // Given - 准备测试数据和模拟行为
//        List<JobInfo> jobs = Arrays.asList(new JobInfo()); // 创建测试用的职位列表
//        when(resumeMapper.getJobList(anyString(), anyString(), anyString(), anyString(),
//                                    anyString(), anyInt(), anyInt(), anyInt(), anyInt(), anyInt())).thenReturn(jobs); // 模拟数据库返回职位列表
//
//        // When - 执行被测试的方法，传入各种筛选条件
//        List<JobInfo> result = resumeService.getJobList("Java", "腾讯", "开发", "深圳", "本科", 3, 10000, 20000, 10, 0);
//
//        // Then - 验证结果和调用
//        assertNotNull(result); // 验证返回结果不为空
//        assertEquals(1, result.size()); // 验证返回的职位数量为1
//        verify(resumeMapper).getJobList("Java", "腾讯", "开发", "深圳", "本科", 3, 10000, 20000, 10, 0); // 验证调用了数据访问层方法，参数正确
//    }
//
//    /**
//     * 测试获取职位数量功能 - 成功场景
//     * 验证能够根据筛选条件成功获取职位总数
//     */
//    @Test
//    void testGetJobCount_Success() {
//        // Given - 准备测试数据和模拟行为
//        when(resumeMapper.getJobCount(anyString(), anyString(), anyString(), anyString(),
//                                     anyString(), anyInt(), anyInt(), anyInt())).thenReturn(50); // 模拟数据库返回职位数量50
//
//        // When - 执行被测试的方法，传入各种筛选条件
//        int result = resumeService.getJobCount("Java", "腾讯", "开发", "深圳", "本科", 3, 10000, 20000);
//
//        // Then - 验证结果和调用
//        assertEquals(50, result); // 验证返回的职位数量为50
//        verify(resumeMapper).getJobCount("Java", "腾讯", "开发", "深圳", "本科", 3, 10000, 20000); // 验证调用了数据访问层方法，参数正确
//    }
//}