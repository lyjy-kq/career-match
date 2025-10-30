package org.paddleproject.paddle.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * LaTeX编译工具类，用于在服务器端将LaTeX源代码编译为PDF
 */
@Component
public class LatexCompiler {
    private static final Logger logger = LoggerFactory.getLogger(LatexCompiler.class);
    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir");

    /**
     * 编译LaTeX源码为PDF，支持指定工作目录
     * @param latexContent LaTeX源码内容
     * @param workDir 工作目录（包含images/avatar.png等资源）
     * @return 编译后的PDF文件路径
     * @throws Exception 编译过程中的异常
     */
    /**
     * 编译LaTeX源码为PDF文件
     * 
     * @param latexContent LaTeX源码内容字符串
     * @param workDir 工作目录路径，包含images/avatar.png等资源文件
     * @return 编译成功后的PDF文件对象
     * @throws Exception 编译过程中的各种异常
     */
    public File compile(String latexContent, String workDir) throws Exception {
        // 步骤1: 准备文件路径
        Path tempDir = Paths.get(workDir);                    // 获取工作目录路径
        Path texFile = tempDir.resolve("resume.tex");         // LaTeX源文件路径
        Path pdfFile = tempDir.resolve("resume.pdf");         // 生成的PDF文件路径
        
        // 步骤2: 将LaTeX内容写入临时文件
        // 只有当文件不存在时才写入，避免重复写入
        if (!Files.exists(texFile)) {
            Files.write(texFile, 
                       latexContent.getBytes(StandardCharsets.UTF_8), 
                       StandardOpenOption.CREATE, 
                       StandardOpenOption.WRITE);
        }
        logger.info("LaTeX源文件已保存到: {}", texFile);
        
        try {
            // 步骤3: 构建XeLaTeX编译命令
            ProcessBuilder pb = new ProcessBuilder(
                "xelatex",                                    // 使用XeLaTeX编译器（支持中文）
                "-interaction=nonstopmode",                   // 非交互模式，遇到错误不停止
                "-output-directory=" + tempDir.toString(),    // 指定输出目录
                texFile.toString()                           // 要编译的.tex文件路径
            );
            
            // 设置工作目录，确保LaTeX能找到图片等资源文件
            pb.directory(tempDir.toFile());
            
            // 将标准输出和错误输出合并到同一个流
            pb.redirectErrorStream(true);
            
            // 步骤4: 启动编译进程
            Process process = pb.start();
            
            // 步骤5: 收集编译输出信息
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));
                 BufferedReader errReader = new BufferedReader(
                    new InputStreamReader(process.getErrorStream()))) {
                
                String line;
                // 读取标准输出
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
                // 读取错误输出
                while ((line = errReader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            
            // 输出编译日志（调试用）
            System.out.println("XeLaTeX编译输出: " + output);
            logger.debug("XeLaTeX编译输出: {}", output);
            
            // 步骤6: 等待编译完成，设置60秒超时
            boolean completed = process.waitFor(60, TimeUnit.SECONDS);
            if (!completed) {
                // 超时处理：强制终止进程
                process.destroyForcibly();
                throw new Exception("LaTeX编译超时");
            }
            
            // 步骤7: 检查编译结果
            int exitValue = process.exitValue();
            if (exitValue != 0) {
                // 编译失败，抛出异常
                throw new Exception("LaTeX编译失败，退出码: " + exitValue);
            }
            
            // 步骤8: 验证PDF文件是否生成成功
            File pdf = pdfFile.toFile();
            if (!pdf.exists() || pdf.length() == 0) {
                throw new Exception("PDF文件生成失败");
            }
            
            // 编译成功，记录日志并返回PDF文件
            logger.info("LaTeX编译成功，PDF文件位置: {}", pdfFile);
            return pdf;
            
        } catch (Exception e) {
            // 异常处理：记录错误日志并重新抛出异常
            logger.error("LaTeX编译出错", e);
            throw e;
        }
    }
    
    /**
     * 清理临时文件
     * 
     * @param file 需要清理的文件
     */
    public void cleanup(File file) {
        if (file != null && file.exists()) {
            try {
                // 获取临时目录路径
                Path tempDir = file.getParentFile().toPath();
                
                // 删除目录下所有文件
                Files.walk(tempDir)
                    .sorted((a, b) -> -a.compareTo(b)) // 逆序排列，确保先删除子文件
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (Exception e) {
                            logger.warn("删除临时文件失败: {}", path, e);
                        }
                    });
                
                logger.info("已清理临时文件及目录: {}", tempDir);
            } catch (Exception e) {
                logger.error("清理临时文件时出错", e);
            }
        }
    }
} 