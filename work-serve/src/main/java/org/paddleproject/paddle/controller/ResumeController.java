package org.paddleproject.paddle.controller;

import lombok.extern.slf4j.Slf4j;
import org.paddleproject.paddle.entity.Resume;
import org.paddleproject.paddle.entity.Result;
import org.paddleproject.paddle.entity.User;
import org.paddleproject.paddle.entity.JobInfo;
import org.paddleproject.paddle.service.ResumeService;
import org.paddleproject.paddle.utils.LatexCompiler;
import org.paddleproject.paddle.utils.TokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.io.InputStream;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;

@Slf4j
@CrossOrigin(origins="*")
@RestController
@RequestMapping("/resume")
public class ResumeController {

    // DeepSeek AI 的 API Key
    private static final String DEEPSEEK_API_KEY = "sk-c0f7f09b1ee045569b67666da4662985";
    // DeepSeek AI 的 API 地址
    private static final String DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions";

    @Autowired
    private ResumeService resumeService; // 简历业务逻辑服务
    
    @Autowired
    private RestTemplate restTemplate; // 用于远程调用第三方API
    
    @Autowired
    private LatexCompiler latexCompiler; // LaTeX 编译工具类
    
    /**
     * 如果RestTemplate没有被配置，自动注入一个默认实例
     */
    @Autowired(required = false)
    public void setRestTemplate(RestTemplate restTemplate) {
        if (this.restTemplate == null) {
            this.restTemplate = new RestTemplate();
        }
    }
    
    /**
     * 获取当前用户的简历信息
     * @param request HTTP请求对象（用于获取token）
     * @return Result对象，包含简历信息或错误信息
     */
    @GetMapping("/info")
    public Result getResumeInfo(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization"); // 获取前端传来的token
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                User userFromToken = TokenUtil.parsePayloadWithUser(token); // 解析token获取用户信息
                
                if (userFromToken != null) {
                    Resume resume = resumeService.getResumeByUserId(userFromToken.getUserId()); // 查询简历
                    if (resume != null) {
                        return Result.success(resume);
                    } else {
                        // 如果用户还没有创建简历，返回空对象而不是错误信息
                        return Result.success(null);
                    }
                }
            }
            return Result.error("获取简历信息失败，请先登录");
        } catch (Exception e) {
            log.error("获取简历信息异常", e);
            return Result.error("获取简历信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 保存或更新简历
     * @param resume 简历对象
     * @param request HTTP请求对象
     * @return Result对象，包含操作结果
     */
    @PostMapping("/save")
    public Result saveResume(@RequestBody Resume resume, HttpServletRequest request) {
        try {
            // 添加日志，排查city字段
            System.out.println("[DEBUG] 收到的city字段: " + resume.getCity());
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                User userFromToken = TokenUtil.parsePayloadWithUser(token);
                
                if (userFromToken != null) {
                    resume.setUserId(userFromToken.getUserId());
                    Resume existingResume = resumeService.getResumeByUserId(userFromToken.getUserId());
                    
                    boolean success;
                    if (existingResume == null) {
                        // 创建新简历
                        success = resumeService.createResume(resume);
                        if (success) {
                            return Result.success("简历创建成功");
                        }
                    } else {
                        // 更新现有简历
                        success = resumeService.updateResume(resume);
                        if (success) {
                            return Result.success("简历更新成功");
                        }
                    }
                }
            }
            return Result.error("保存简历失败，请先登录");
        } catch (Exception e) {
            log.error("保存简历信息异常", e);
            return Result.error("保存简历失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除当前用户的简历
     * @param request HTTP请求对象
     * @return Result对象，包含操作结果
     */
    @DeleteMapping("/delete")
    public Result deleteResume(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                User userFromToken = TokenUtil.parsePayloadWithUser(token);
                
                if (userFromToken != null) {
                    boolean success = resumeService.deleteResume(userFromToken.getUserId());
                    if (success) {
                        return Result.success("简历删除成功");
                    }
                }
            }
            return Result.error("删除简历失败，请先登录");
        } catch (Exception e) {
            log.error("删除简历信息异常", e);
            return Result.error("删除简历失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新简历头像
     * @param requestBody 包含头像base64字符串
     * @param request HTTP请求对象
     * @return Result对象，包含操作结果
     */
    @PostMapping("/updateAvatar")
    public Result updateAvatar(@RequestBody Map<String, String> requestBody, HttpServletRequest request) {
        try {
            String avatar = requestBody.get("avatar");
            log.info("收到简历头像更新请求，头像数据长度: {}", avatar != null ? avatar.length() : 0);
            
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                User userFromToken = TokenUtil.parsePayloadWithUser(token);
                
                // 检查头像数据是否过长 - 限制到10MB
                if (avatar != null && avatar.length() > 10 * 1024 * 1024) {
                    log.warn("头像数据过大: {} 字节", avatar.length());
                    return Result.error("头像数据过大，请上传小于10MB的图片");
                }

                // 新增：如果没有简历，先自动创建空简历
                Resume existingResume = resumeService.getResumeByUserId(userFromToken.getUserId());
                if (existingResume == null) {
                    Resume newResume = new Resume();
                    newResume.setUserId(userFromToken.getUserId());
                    // 可选：可预填用户名、邮箱等信息
                    newResume.setName(userFromToken.getUsername());
                    newResume.setEmail(userFromToken.getEmail());
                    boolean createSuccess = resumeService.createResume(newResume);
                    if (!createSuccess) {
                        log.error("用户 {} 自动创建简历失败", userFromToken.getUserId());
                        return Result.error("自动创建简历失败，无法上传头像");
                    }
                }
                
                boolean success = resumeService.updateAvatar(userFromToken.getUserId(), avatar);
                if (success) {
                    log.info("用户 {} 简历头像更新成功", userFromToken.getUserId());
                    return Result.success("头像更新成功");
                } else {
                    log.error("用户 {} 简历头像更新失败", userFromToken.getUserId());
                    return Result.error("头像更新失败");
                }
            }
            log.error("简历头像更新失败：无效的token");
            return Result.error("头像更新失败");
        } catch (Exception e) {
            log.error("简历头像更新异常", e);
            return Result.error("头像更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 在线调用第三方LaTeX服务编译PDF
     * @param payload 包含latex源码
     * @param response HTTP响应对象
     */
    @PostMapping("/compile-latex")
    public void compileLatex(@RequestBody Map<String, String> payload, HttpServletResponse response) {
        try {
            String latexContent = payload.get("latex");
            if (latexContent == null || latexContent.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("LaTeX内容不能为空");
                return;
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("text", latexContent);
            
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            
            ResponseEntity<byte[]> latexResponse = restTemplate.exchange(
                "https://latexonline.cc/compile",
                HttpMethod.POST,
                requestEntity,
                byte[].class
            );
            
            response.setStatus(latexResponse.getStatusCode().value());
            response.setContentType(MediaType.APPLICATION_PDF_VALUE);
            response.getOutputStream().write(latexResponse.getBody());
            
        } catch (Exception e) {
            log.error("PDF编译失败", e);
            try {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("PDF编译失败: " + e.getMessage());
            } catch (Exception ex) {
                log.error("无法写入错误响应", ex);
            }
        }
    }
    
    /**
     * 本地编译LaTeX生成PDF，支持头像图片
     * @param payload 包含latex源码和头像base64
     * @param response HTTP响应对象
     */
    @PostMapping("/compile-latex-local")
    public void compileLatexLocal(@RequestBody Map<String, String> payload, HttpServletResponse response) {
        File pdfFile = null;
        try {
            String latexContent = payload.get("latex"); // LaTeX源码
            String avatarBase64 = payload.get("avatar"); // 头像base64
            if (latexContent == null || latexContent.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("LaTeX内容不能为空");
                return;
            }

            log.info("收到LaTeX编译请求，内容大小：{} 字节", latexContent.length());

            String uniqueId = java.util.UUID.randomUUID().toString(); // 生成唯一临时目录
            java.nio.file.Path tempDir = java.nio.file.Paths.get(System.getProperty("java.io.tmpdir"), "latex_" + uniqueId);
            java.nio.file.Files.createDirectories(tempDir);

            // 处理头像图片
            if (avatarBase64 != null && avatarBase64.startsWith("data:image")) {
                String base64Data = avatarBase64.substring(avatarBase64.indexOf(",") + 1);
                byte[] imageBytes = java.util.Base64.getDecoder().decode(base64Data);
                java.nio.file.Path imageDir = tempDir.resolve("images");
                java.nio.file.Files.createDirectories(imageDir);
                java.nio.file.Path imagePath = imageDir.resolve("avatar.png");
                java.nio.file.Files.write(imagePath, imageBytes);
                log.info("已写入头像图片: {}", imagePath);
            }

            // 写入LaTeX源码到临时文件
            java.nio.file.Path texFile = tempDir.resolve("resume.tex");
            java.nio.file.Files.write(texFile, latexContent.getBytes(java.nio.charset.StandardCharsets.UTF_8), java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.WRITE);

            // 调用本地LaTeX编译器生成PDF
            pdfFile = latexCompiler.compile(latexContent, tempDir.toString());

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "inline; filename=resume.pdf");
            java.nio.file.Files.copy(pdfFile.toPath(), response.getOutputStream());
            response.getOutputStream().flush();

            log.info("PDF编译成功，已返回给客户端");
        } catch (Exception e) {
            log.error("PDF编译失败", e);
            try {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("PDF编译失败: " + e.getMessage());
            } catch (Exception ex) {
                log.error("无法写入错误响应", ex);
            }
        } finally {
            // 清理临时文件可选
        }
    }

    /**
     * 调用Deepseek Vision AI接口，分析图片内容
     * @param base64Image 图片base64字符串
     * @return 分析结果文本
     */
    private String callDeepseekVisionApi(String base64Image) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(DEEPSEEK_API_KEY);

        Map<String, Object> imageUrl = new HashMap<>();
        imageUrl.put("url", "data:image/jpeg;base64," + base64Image);

        Map<String, Object> contentItemText = new HashMap<>();
        contentItemText.put("type", "text");
        contentItemText.put("text", "这是一个简历的图片，请从中提取并整理出关键的工作经历和技能信息，以清晰的格式输出。");

        Map<String, Object> contentItemImage = new HashMap<>();
        contentItemImage.put("type", "image_url");
        contentItemImage.put("image_url", imageUrl);

        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", List.of(contentItemText, contentItemImage));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "deepseek-chat"); 
        requestBody.put("messages", List.of(message));
        requestBody.put("max_tokens", 3000);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(DEEPSEEK_API_URL, HttpMethod.POST, entity, Map.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> responseMessage = (Map<String, Object>) choices.get(0).get("message");
                    return (String) responseMessage.get("content");
                }
            }
            log.error("Deepseek Vision API did not return expected content. Response: {}", response.getBody());
            return "AI视觉服务返回内容格式不正确";
        } catch (Exception e) {
            log.error("调用Deepseek Vision API时出错", e);
            throw new RuntimeException("调用AI视觉服务失败", e);
        }
    }

    /**
     * 调用Deepseek文本AI接口，分析简历文本内容
     * @param text 简历文本
     * @return 分析结果文本
     */
    private String callDeepseekApi(String text) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(DEEPSEEK_API_KEY);

        String systemContent = "你是一个专业的简历分析助手。请从用户提供的简历文本中提取并整理工作经历和技能信息，去除无用信息，保留关键的工作经验、技能、项目经历等。请以清晰的格式输出，分点输出并换行（比如：1. 工作经历：xxx；2. 技能：xxx；3. 项目经历：xxx 4。自我描述：xxx）小点只能以换行分割。如果用户提供的简历文本中没有工作经历和技能信息，则输出\"请输入有效信息\"。";
        String userContent = String.format("请处理以下简历文本，提取工作经历和技能信息：\n\n%s", text);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "deepseek-chat");

        List<Map<String, String>> messages = List.of(
                Map.of("role", "system", "content", systemContent),
                Map.of("role", "user", "content", userContent)
        );
        requestBody.put("messages", messages);
        requestBody.put("temperature", 0.3);
        requestBody.put("max_tokens", 2000);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(DEEPSEEK_API_URL, HttpMethod.POST, entity, Map.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    @SuppressWarnings("unchecked")
                    Map<String, String> message = (Map<String, String>) choices.get(0).get("message");
                    return message.get("content");
                }
            }
            log.error("Deepseek API did not return expected content. Response: {}", response.getBody());
            return "AI服务返回内容格式不正确";
        } catch (Exception e) {
            log.error("调用Deepseek API时出错", e);
            throw new RuntimeException("调用AI服务失败", e);
        }
    }

    /**
     * 提取上传文件中的文本内容，支持PDF和Word
     * @param file 上传的文件
     * @return 提取的文本内容
     * @throws IOException 文件读取异常
     */
    private String extractText(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new IOException("文件名不能为空");
        }

        String lowerCaseFilename = filename.toLowerCase();

        if (lowerCaseFilename.endsWith(".pdf")) {
            try (InputStream inputStream = file.getInputStream()) {
                byte[] pdfBytes = inputStream.readAllBytes();
                try (PDDocument document = Loader.loadPDF(pdfBytes)) {
                    PDFTextStripper stripper = new PDFTextStripper();
                    return stripper.getText(document);
                }
            }
        } else if (lowerCaseFilename.endsWith(".docx")) {
            try (InputStream inputStream = file.getInputStream();
                 XWPFDocument doc = new XWPFDocument(inputStream)) {
                XWPFWordExtractor extractor = new XWPFWordExtractor(doc);
                return extractor.getText();
            }

        } else {
            throw new IOException("不支持的文件类型: " + filename);
        }
    }

    /**
     * 分析简历内容，支持图片和文本两种类型
     * @param payload 包含type和file字段
     * @return Result对象，包含分析结果或错误信息
     */
    @PostMapping("/api/resume/analyze")
    public Result analyzeResume(@RequestBody Map<String, String> payload) {
        String type = payload.get("type");
        String data = payload.get("file");

        if (type == null || data == null || data.isEmpty()) {
            return Result.error("请求数据无效");
        }

        try {
            String analyzedText;
            if ("base64".equals(type)) {
                // 如果是base64，它已经是图片数据了，直接调用vision api
                // 需要去掉base64数据头 "data:image/jpeg;base64,"
                String base64Data = data.substring(data.indexOf(",") + 1);
                analyzedText = callDeepseekVisionApi(base64Data);
            } else if ("text".equals(type)) {
                // 如果是text，直接调用文本api
                analyzedText = callDeepseekApi(data);
            } else {
                return Result.error("不支持的数据类型");
            }
            return Result.success(Map.of("analyzedText", analyzedText));
        } catch (Exception e) {
            log.error("简历分析时发生未知错误", e);
            return Result.error("简历分析失败: " + e.getMessage());
        }
    }

    /**
     * 获取岗位列表，支持分页和多条件筛选
     */
    @GetMapping("/api/jobs/list")
    public Result getJobList(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(required = false) String job,
        @RequestParam(required = false) String company,
        @RequestParam(required = false) String desc,
        @RequestParam(required = false) String city,
        @RequestParam(required = false) String degree,
        @RequestParam(required = false) Integer experience,
        @RequestParam(required = false) Integer minSalary,
        @RequestParam(required = false) Integer maxSalary
    ) {
        int offset = (page - 1) * size;
        List<JobInfo> jobs = resumeService.getJobList(job, company, desc, city, degree, experience, minSalary, maxSalary, size, offset);
        int total = resumeService.getJobCount(job, company, desc, city, degree, experience, minSalary, maxSalary);
        
        Map<String, Object> response = new HashMap<>();
        response.put("jobs", jobs);
        response.put("total", total);

        return Result.success(response);
    }

    /**
     * 根据岗位ID获取岗位详情
     */
    @GetMapping("/api/jobs/{jobId}")
    public Result getJobById(@PathVariable Integer jobId) {
        JobInfo jobInfo = resumeService.getJobById(jobId);
        if (jobInfo != null) {
            return Result.success(jobInfo);
        } else {
            return Result.error("未找到指定ID的岗位");
        }
    }
} 