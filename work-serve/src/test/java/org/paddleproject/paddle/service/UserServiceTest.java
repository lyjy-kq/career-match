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
//// 导入项目相关类
//import org.paddleproject.paddle.entity.User;
//import org.paddleproject.paddle.mapper.UserMapper;
//import org.paddleproject.paddle.service.UserServiceImplement;
//import org.paddleproject.paddle.utils.PasswordUtil;
//
//// 导入JUnit断言方法
//import static org.junit.jupiter.api.Assertions.*;
//// 导入Mockito静态方法
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyInt;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.*;
//
///**
// * 用户服务测试类
// * 使用JUnit 5和Mockito框架测试UserServiceImplement类的各种功能
// * 包括账户创建、登录、信息管理、密码管理等功能的测试
// */
//@ExtendWith(MockitoExtension.class)
//class UserServiceTest {
//
//    /**
//     * 模拟用户数据访问层
//     * 用于模拟数据库操作，避免真实数据库依赖
//     */
//    @Mock
//    private UserMapper userMapper;
//
//    /**
//     * 被测试的用户服务实现类
//     * Mockito会自动将模拟的userMapper注入到这个对象中
//     */
//    @InjectMocks
//    private UserServiceImplement userService;
//
//    /**
//     * 测试用的用户对象
//     * 在每个测试方法执行前都会重新初始化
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
//        // 创建测试用户对象并设置基础属性
//        testUser = new User();
//        testUser.setUserId(1);                    // 设置用户ID
//        testUser.setUsername("testuser");         // 设置用户名
//        testUser.setAccountName("Test User");     // 设置账户名称
//        testUser.setEmail("test@example.com");    // 设置邮箱
//        testUser.setPhone("13800138000");         // 设置手机号
//        testUser.setPassword("hashedPassword:salt"); // 设置加密后的密码（格式：哈希值:盐值）
//    }
//
//    /**
//     * 测试账户创建功能 - 成功场景
//     * 验证当用户名不存在时，能够成功创建新账户并返回JWT token
//     */
//    @Test
//    void testCreateAccount_Success() {
//        // Given - 准备测试数据和模拟行为
//        when(userMapper.getByUsername(any(User.class))).thenReturn(null);  // 模拟用户名不存在
//        doNothing().when(userMapper).insertUser(any(User.class));          // 模拟插入用户成功
//        when(userMapper.getByUsernameAndPw(any(User.class))).thenReturn(testUser);  // 模拟登录验证成功
//
//        // When - 执行被测试的方法
//        String result = userService.createAccount(testUser);
//
//        // Then - 验证结果和调用
//        assertNotNull(result);  // 验证返回结果不为空
//        assertTrue(result.length() > 0); // 验证返回的是JWT token（长度大于0）
//        verify(userMapper).getByUsername(any(User.class));  // 验证调用了检查用户名方法
//        verify(userMapper).insertUser(testUser);            // 验证调用了插入用户方法
//        verify(userMapper).getByUsernameAndPw(any(User.class)); // 验证调用了登录验证方法
//    }
//
//    /**
//     * 测试账户创建功能 - 用户名已存在场景
//     * 验证当用户名已存在时，创建账户失败并返回null
//     */
//    @Test
//    void testCreateAccount_UsernameExists() {
//        // Given - 准备测试数据，模拟用户名已存在
//        when(userMapper.getByUsername(any(User.class))).thenReturn(testUser);
//
//        // When - 执行被测试的方法
//        String result = userService.createAccount(testUser);
//
//        // Then - 验证结果
//        assertNull(result); // 验证返回null，表示创建失败
//        verify(userMapper).getByUsername(any(User.class));  // 验证调用了检查用户名方法
//        verify(userMapper, never()).insertUser(any(User.class)); // 验证没有调用插入方法
//    }
//
//    /**
//     * 测试账户创建功能 - 插入失败场景
//     * 验证当数据库插入操作失败时，创建账户失败并返回null
//     */
//    @Test
//    void testCreateAccount_InsertFailed() {
//        // Given - 准备测试数据，模拟插入失败
//        when(userMapper.getByUsername(any(User.class))).thenReturn(null);  // 用户名不存在
//        doNothing().when(userMapper).insertUser(any(User.class));          // 模拟插入操作
//        when(userMapper.getByUsernameAndPw(any(User.class))).thenReturn(null); // 模拟登录验证失败
//
//        // When - 执行被测试的方法
//        String result = userService.createAccount(testUser);
//
//        // Then - 验证结果
//        assertNull(result); // 验证返回null，表示创建失败
//        verify(userMapper).getByUsername(any(User.class));  // 验证调用了检查用户名方法
//        verify(userMapper).insertUser(testUser);            // 验证调用了插入方法
//        verify(userMapper).getByUsernameAndPw(any(User.class)); // 验证调用了登录验证方法
//    }
//
//    /**
//     * 测试用户登录功能 - 成功场景
//     * 验证当用户名和密码正确时，能够成功登录并返回JWT token
//     */
//    @Test
//    void testLogin_Success() {
//        // Given - 准备测试数据
//        User loginUser = new User();
//        loginUser.setUsername("testuser");     // 设置登录用户名
//        loginUser.setPassword("correctPassword"); // 设置登录密码
//
//        when(userMapper.getByUsername(any(User.class))).thenReturn(testUser); // 模拟找到用户
//
//        // When - 执行被测试的方法
//        String result = userService.login(loginUser);
//
//        // Then - 验证结果
//        assertNotNull(result);  // 验证返回结果不为空
//        assertTrue(result.length() > 0); // 验证返回的是JWT token
//        verify(userMapper).getByUsername(any(User.class)); // 验证调用了根据用户名查找方法
//    }
//
//    /**
//     * 测试用户登录功能 - 用户不存在场景
//     * 验证当用户名不存在时，登录失败并返回null
//     */
//    @Test
//    void testLogin_UserNotFound() {
//        // Given - 准备测试数据，模拟用户不存在
//        User loginUser = new User();
//        loginUser.setUsername("nonexistent");  // 设置不存在的用户名
//        loginUser.setPassword("password");     // 设置密码
//
//        when(userMapper.getByUsername(any(User.class))).thenReturn(null); // 模拟用户不存在
//
//        // When - 执行被测试的方法
//        String result = userService.login(loginUser);
//
//        // Then - 验证结果
//        assertNull(result); // 验证返回null，表示登录失败
//        verify(userMapper).getByUsername(any(User.class)); // 验证调用了根据用户名查找方法
//    }
//
//    /**
//     * 测试获取用户信息功能 - 成功场景
//     * 验证能够根据用户ID成功获取用户信息
//     */
//    @Test
//    void testGetUserInfo_Success() {
//        // Given - 准备测试数据
//        Integer userId = 1;  // 设置用户ID
//        when(userMapper.getById(userId)).thenReturn(testUser); // 模拟找到用户
//
//        // When - 执行被测试的方法
//        User result = userService.getUserInfo(userId);
//
//        // Then - 验证结果
//        assertNotNull(result);  // 验证返回结果不为空
//        assertEquals(testUser.getUserId(), result.getUserId());     // 验证用户ID正确
//        assertEquals(testUser.getUsername(), result.getUsername()); // 验证用户名正确
//        verify(userMapper).getById(userId); // 验证调用了根据ID查找方法
//    }
//
//    /**
//     * 测试获取用户信息功能 - 用户不存在场景
//     * 验证当用户ID不存在时，返回null
//     */
//    @Test
//    void testGetUserInfo_NotFound() {
//        // Given - 准备测试数据，模拟用户不存在
//        Integer userId = 999;  // 设置不存在的用户ID
//        when(userMapper.getById(userId)).thenReturn(null); // 模拟用户不存在
//
//        // When - 执行被测试的方法
//        User result = userService.getUserInfo(userId);
//
//        // Then - 验证结果
//        assertNull(result); // 验证返回null
//        verify(userMapper).getById(userId); // 验证调用了根据ID查找方法
//    }
//
//    /**
//     * 测试更新用户信息功能 - 成功场景
//     * 验证能够成功更新用户信息
//     */
//    @Test
//    void testUpdateUserInfo_Success() {
//        // Given - 准备测试数据
//        when(userMapper.getById(anyInt())).thenReturn(testUser); // 模拟找到用户
//        doNothing().when(userMapper).updateUser(any(User.class)); // 模拟更新成功
//
//        // When - 执行被测试的方法
//        boolean result = userService.updateUserInfo(testUser);
//
//        // Then - 验证结果
//        assertTrue(result); // 验证更新成功
//        // 验证调用了两次getById：一次检查用户存在，一次验证更新结果
//        verify(userMapper, times(2)).getById(testUser.getUserId());
//        verify(userMapper).updateUser(testUser); // 验证调用了更新方法
//    }
//
//    /**
//     * 测试更新用户信息功能 - 用户不存在场景
//     * 验证当用户不存在时，更新失败
//     */
//    @Test
//    void testUpdateUserInfo_UserNotFound() {
//        // Given - 准备测试数据，模拟用户不存在
//        when(userMapper.getById(anyInt())).thenReturn(null); // 模拟用户不存在
//
//        // When - 执行被测试的方法
//        boolean result = userService.updateUserInfo(testUser);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证更新失败
//        verify(userMapper).getById(testUser.getUserId()); // 验证调用了查找方法
//        verify(userMapper, never()).updateUser(any(User.class)); // 验证没有调用更新方法
//    }
//
//    /**
//     * 测试更新用户信息功能 - 更新失败场景
//     * 验证当数据库更新操作失败时，返回false
//     */
//    @Test
//    void testUpdateUserInfo_UpdateFailed() {
//        // Given - 准备测试数据，模拟更新失败
//        when(userMapper.getById(anyInt())).thenReturn(testUser); // 模拟找到用户
//        doThrow(new RuntimeException("Database error")).when(userMapper).updateUser(any(User.class)); // 模拟更新异常
//
//        // When - 执行被测试的方法
//        boolean result = userService.updateUserInfo(testUser);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证更新失败
//        verify(userMapper).getById(testUser.getUserId()); // 验证调用了查找方法
//        verify(userMapper).updateUser(testUser); // 验证调用了更新方法
//    }
//
//    /**
//     * 测试更新密码功能 - 成功场景
//     * 验证能够成功更新用户密码
//     */
//    @Test
//    void testUpdatePassword_Success() {
//        // Given - 准备测试数据
//        Integer userId = 1;  // 设置用户ID
//        String oldPassword = "oldPassword";  // 设置旧密码
//        String newPassword = "newPassword";  // 设置新密码
//
//        when(userMapper.getById(userId)).thenReturn(testUser); // 模拟找到用户
//        doNothing().when(userMapper).updatePassword(any(User.class)); // 模拟更新密码成功
//
//        // When - 执行被测试的方法
//        boolean result = userService.updatePassword(userId, oldPassword, newPassword);
//
//        // Then - 验证结果
//        assertTrue(result); // 验证更新成功
//        verify(userMapper).getById(userId); // 验证调用了查找方法
//        verify(userMapper).updatePassword(any(User.class)); // 验证调用了更新密码方法
//    }
//
//    /**
//     * 测试更新密码功能 - 用户不存在场景
//     * 验证当用户不存在时，密码更新失败
//     */
//    @Test
//    void testUpdatePassword_UserNotFound() {
//        // Given - 准备测试数据，模拟用户不存在
//        Integer userId = 999;  // 设置不存在的用户ID
//        String oldPassword = "oldPassword";  // 设置旧密码
//        String newPassword = "newPassword";  // 设置新密码
//
//        when(userMapper.getById(userId)).thenReturn(null); // 模拟用户不存在
//
//        // When - 执行被测试的方法
//        boolean result = userService.updatePassword(userId, oldPassword, newPassword);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证更新失败
//        verify(userMapper).getById(userId); // 验证调用了查找方法
//        verify(userMapper, never()).updatePassword(any(User.class)); // 验证没有调用更新密码方法
//    }
//
//    /**
//     * 测试更新头像功能 - 成功场景
//     * 验证能够成功更新用户头像
//     */
//    @Test
//    void testUpdateAvatar_Success() {
//        // Given - 准备测试数据
//        Integer userId = 1;  // 设置用户ID
//        // 设置有效的Base64编码图片数据
//        String avatar = "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD/2wBDAAYEBQYFBAYGBQYHBwYIChAKCgkJChQODwwQFxQYGBcUFhYaHSUfGhsjHBYWICwgIyYnKSopGR8tMC0oMCUoKSj/2wBDAQcHBwoIChMKChMoGhYaKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCj/wAARCAABAAEDASIAAhEBAxEB/8QAFQABAQAAAAAAAAAAAAAAAAAAAAv/xAAUEAEAAAAAAAAAAAAAAAAAAAAA/8QAFQEBAQAAAAAAAAAAAAAAAAAAAAX/xAAUEQEAAAAAAAAAAAAAAAAAAAAA/9oADAMBAAIRAxEAPwCdABmX/9k=";
//
//        when(userMapper.getById(userId)).thenReturn(testUser); // 模拟找到用户
//        doNothing().when(userMapper).updateAvatar(any(User.class)); // 模拟更新头像成功
//
//        // When - 执行被测试的方法
//        boolean result = userService.updateAvatar(userId, avatar);
//
//        // Then - 验证结果
//        assertTrue(result); // 验证更新成功
//        verify(userMapper).getById(userId); // 验证调用了查找方法
//        verify(userMapper).updateAvatar(any(User.class)); // 验证调用了更新头像方法
//    }
//
//    /**
//     * 测试更新头像功能 - 用户不存在场景
//     * 验证当用户不存在时，头像更新失败
//     */
//    @Test
//    void testUpdateAvatar_UserNotFound() {
//        // Given - 准备测试数据，模拟用户不存在
//        Integer userId = 999;  // 设置不存在的用户ID
//        String avatar = "data:image/jpeg;base64,test";  // 设置头像数据
//
//        when(userMapper.getById(userId)).thenReturn(null); // 模拟用户不存在
//
//        // When - 执行被测试的方法
//        boolean result = userService.updateAvatar(userId, avatar);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证更新失败
//        verify(userMapper).getById(userId); // 验证调用了查找方法
//        verify(userMapper, never()).updateAvatar(any(User.class)); // 验证没有调用更新头像方法
//    }
//
//    /**
//     * 测试更新头像功能 - 无效格式场景
//     * 验证当头像格式无效时，更新失败
//     */
//    @Test
//    void testUpdateAvatar_InvalidFormat() {
//        // Given - 准备测试数据，设置无效的头像格式
//        Integer userId = 1;  // 设置用户ID
//        String avatar = "invalid-format";  // 设置无效的头像格式
//
//        when(userMapper.getById(userId)).thenReturn(testUser); // 模拟找到用户
//
//        // When - 执行被测试的方法
//        boolean result = userService.updateAvatar(userId, avatar);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证更新失败
//        verify(userMapper).getById(userId); // 验证调用了查找方法
//        verify(userMapper, never()).updateAvatar(any(User.class)); // 验证没有调用更新头像方法
//    }
//
//    /**
//     * 测试更新头像功能 - 空头像场景
//     * 验证当头像是null时，更新失败
//     */
//    @Test
//    void testUpdateAvatar_NullAvatar() {
//        // Given - 准备测试数据，设置空头像
//        Integer userId = 1;  // 设置用户ID
//        String avatar = null;  // 设置空头像
//
//        // When - 执行被测试的方法
//        boolean result = userService.updateAvatar(userId, avatar);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证更新失败
//        verify(userMapper, never()).updateAvatar(any(User.class)); // 验证没有调用更新头像方法
//    }
//
//    /**
//     * 测试重置密码功能 - 成功场景
//     * 验证能够成功重置用户密码（通过邮箱）
//     */
//    @Test
//    void testResetPassword_Success() {
//        // Given - 准备测试数据
//        String email = "test@example.com";  // 设置邮箱地址
//        when(userMapper.getByEmail(email)).thenReturn(testUser); // 模拟找到用户
//        doNothing().when(userMapper).updatePassword(any(User.class)); // 模拟更新密码成功
//
//        // When - 执行被测试的方法
//        boolean result = userService.resetPassword(email);
//
//        // Then - 验证结果
//        assertTrue(result); // 验证重置成功
//        verify(userMapper).getByEmail(email); // 验证调用了根据邮箱查找方法
//        verify(userMapper).updatePassword(any(User.class)); // 验证调用了更新密码方法
//    }
//
//    /**
//     * 测试重置密码功能 - 用户不存在场景
//     * 验证当邮箱对应的用户不存在时，重置失败
//     */
//    @Test
//    void testResetPassword_UserNotFound() {
//        // Given - 准备测试数据，模拟用户不存在
//        String email = "nonexistent@example.com";  // 设置不存在的邮箱
//        when(userMapper.getByEmail(email)).thenReturn(null); // 模拟用户不存在
//
//        // When - 执行被测试的方法
//        boolean result = userService.resetPassword(email);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证重置失败
//        verify(userMapper).getByEmail(email); // 验证调用了根据邮箱查找方法
//        verify(userMapper, never()).updatePassword(any(User.class)); // 验证没有调用更新密码方法
//    }
//
//    /**
//     * 测试删除账户功能 - 成功场景
//     * 验证能够成功删除用户账户
//     */
//    @Test
//    void testDeleteAccount_Success() {
//        // Given - 准备测试数据
//        Integer userId = 1;  // 设置用户ID
//        doNothing().when(userMapper).deleteUser(userId); // 模拟删除成功
//
//        // When - 执行被测试的方法
//        boolean result = userService.deleteAccount(userId);
//
//        // Then - 验证结果
//        assertTrue(result); // 验证删除成功
//        verify(userMapper).deleteUser(userId); // 验证调用了删除方法
//    }
//
//    /**
//     * 测试删除账户功能 - 失败场景
//     * 验证当数据库删除操作失败时，返回false
//     */
//    @Test
//    void testDeleteAccount_Failed() {
//        // Given - 准备测试数据，模拟删除失败
//        Integer userId = 1;  // 设置用户ID
//        doThrow(new RuntimeException("Database error")).when(userMapper).deleteUser(userId); // 模拟删除异常
//
//        // When - 执行被测试的方法
//        boolean result = userService.deleteAccount(userId);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证删除失败
//        verify(userMapper).deleteUser(userId); // 验证调用了删除方法
//    }
//
//    /**
//     * 测试检查用户名可用性功能 - 用户名可用场景
//     * 验证当用户名不存在时，返回true表示可用
//     */
//    @Test
//    void testCheckUsername_Available() {
//        // Given - 准备测试数据，模拟用户名不存在
//        String username = "newuser";  // 设置新用户名
//        when(userMapper.getByUsername(any(User.class))).thenReturn(null); // 模拟用户名不存在
//
//        // When - 执行被测试的方法
//        boolean result = userService.checkUsername(username);
//
//        // Then - 验证结果
//        assertTrue(result); // 验证返回true，表示用户名可用
//        verify(userMapper).getByUsername(any(User.class)); // 验证调用了检查用户名方法
//    }
//
//    /**
//     * 测试检查用户名可用性功能 - 用户名已占用场景
//     * 验证当用户名已存在时，返回false表示不可用
//     */
//    @Test
//    void testCheckUsername_Taken() {
//        // Given - 准备测试数据，模拟用户名已存在
//        String username = "existinguser";  // 设置已存在的用户名
//        when(userMapper.getByUsername(any(User.class))).thenReturn(testUser); // 模拟用户名已存在
//
//        // When - 执行被测试的方法
//        boolean result = userService.checkUsername(username);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证返回false，表示用户名不可用
//        verify(userMapper).getByUsername(any(User.class)); // 验证调用了检查用户名方法
//    }
//
//    /**
//     * 测试检查邮箱可用性功能 - 邮箱可用场景
//     * 验证当邮箱不存在时，返回true表示可用
//     */
//    @Test
//    void testCheckEmail_Available() {
//        // Given - 准备测试数据，模拟邮箱不存在
//        String email = "new@example.com";  // 设置新邮箱
//        when(userMapper.getByEmail(email)).thenReturn(null); // 模拟邮箱不存在
//
//        // When - 执行被测试的方法
//        boolean result = userService.checkEmail(email);
//
//        // Then - 验证结果
//        assertTrue(result); // 验证返回true，表示邮箱可用
//        verify(userMapper).getByEmail(email); // 验证调用了检查邮箱方法
//    }
//
//    /**
//     * 测试检查邮箱可用性功能 - 邮箱已占用场景
//     * 验证当邮箱已存在时，返回false表示不可用
//     */
//    @Test
//    void testCheckEmail_Taken() {
//        // Given - 准备测试数据，模拟邮箱已存在
//        String email = "existing@example.com";  // 设置已存在的邮箱
//        when(userMapper.getByEmail(email)).thenReturn(testUser); // 模拟邮箱已存在
//
//        // When - 执行被测试的方法
//        boolean result = userService.checkEmail(email);
//
//        // Then - 验证结果
//        assertFalse(result); // 验证返回false，表示邮箱不可用
//        verify(userMapper).getByEmail(email); // 验证调用了检查邮箱方法
//    }
//}