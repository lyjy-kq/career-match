# 在服务器上配置LaTeX环境

本文档介绍如何在服务器上安装和配置LaTeX环境，以支持简历PDF的专业排版导出功能。

## 环境要求

- 服务器操作系统：Linux (推荐Ubuntu/Debian)或Windows Server
- 存储空间：完整安装TeX Live约需要5-7GB空间
- 内存：至少2GB RAM用于编译复杂文档

## 安装步骤

### 在Ubuntu/Debian上安装

```bash
# 安装基础TeX Live环境
sudo apt-get update
sudo apt-get install -y texlive-xetex texlive-fonts-recommended texlive-lang-cjk

# 安装额外需要的中文字体和模板
sudo apt-get install -y texlive-fonts-extra texlive-latex-extra 

# 如果需要使用特定中文字体，可以安装系统字体
sudo apt-get install -y fonts-wqy-microhei fonts-wqy-zenhei
```

### 在Windows服务器上安装

1. 下载TeX Live安装包：https://www.tug.org/texlive/acquire-netinstall.html
2. 运行install-tl-windows.bat
3. 在安装界面中选择以下组件：
   - XeTeX
   - 基本字体
   - 额外字体
   - CJK语言支持
4. 完成安装后，确保将TeX Live的bin目录添加到系统PATH环境变量

## 验证安装

安装完成后，可以通过以下命令验证环境是否正确配置：

```bash
# 检查xelatex命令是否可用
xelatex --version

# 创建一个简单的测试文件
echo '\documentclass{article}\begin{document}Hello World!\end{document}' > test.tex

# 尝试编译
xelatex test.tex

# 检查是否生成了PDF文件
ls -la test.pdf
```

## 中文字体配置

为了正确支持中文，需要确保服务器上安装了合适的中文字体。默认情况下，TeX Live安装会包含一些基本的中文字体。

如果需要使用武大特定的模板和字体，请将相关字体文件放置在以下目录：

```
/usr/local/texlive/2022/texmf-dist/fonts/
```

或在Windows上：

```
C:\texlive\2022\texmf-dist\fonts\
```

## 调整配置参数

在`work-serve/src/main/java/org/paddleproject/paddle/utils/LatexCompiler.java`中，可以根据服务器环境调整以下参数：

1. 编译超时时间（默认60秒）
2. 临时文件存储位置
3. 执行命令（可能需要使用完整路径）

## 故障排除

如果编译过程中遇到问题：

1. 检查服务器日志
2. 确保Java应用有足够权限执行xelatex命令
3. 检查临时目录的读写权限
4. 对于中文文档，确保使用的是XeTeX或LuaTeX引擎，并且字体路径正确

## 相关资源

- [TeX Live文档](https://tug.org/texlive/doc.html)
- [中文TeX专栏](https://www.latexstudio.net/)
- [XeTeX使用指南](https://www.overleaf.com/learn/latex/XeLaTeX)

## 联系支持

如有任何问题，请联系系统管理员或开发团队。 