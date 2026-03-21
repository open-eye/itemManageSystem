# Design Tokens 文件清单

## 📦 已生成的文件

### 1. `tailwind.config.js`
Tailwind CSS 配置文件，包含完整的 Design Tokens 定义。

**用途**:
- 在前端项目中使用 Tailwind CSS
- 包含颜色、字体、间距、圆角、阴影等所有设计 token
- 支持 Light / Dark 双主题

**使用方法**:
```bash
# 复制到项目根目录
cp tailwind.config.js /path/to/your/project/

# 或合并到现有配置中
```

---

### 2. `figma-tokens.json`
Figma Tokens 插件可导入的 JSON 格式。

**用途**:
- 在 Figma 中使用 Figma Tokens 插件导入
- 保持设计与代码的 Design Token 一致性
- 支持主题切换预览

**使用方法**:
1. 打开 Figma 文件
2. 运行 "Figma Tokens" 插件
3. 点击 "Load" / "Import"
4. 选择此 JSON 文件导入

---

### 3. `design-tokens.css`
CSS 变量版本的 Design Tokens。

**用途**:
- 在不使用 Tailwind CSS 的项目中使用
- 提供 CSS 自定义属性
- 支持 Light / Dark 主题切换

**使用方法**:
```html
<!-- 在 HTML 中引入 -->
<link rel="stylesheet" href="design-tokens.css">

<!-- 使用 CSS 变量 -->
<style>
  .my-button {
    background-color: var(--color-primary-500);
    padding: var(--spacing-3) var(--spacing-6);
    border-radius: var(--border-radius-lg);
  }
</style>
```

---

### 4. `README.md`
详细的使用文档和设计规范说明。

**包含内容**:
- 设计系统概览
- Tailwind CSS 使用指南
- Figma Tokens 使用指南
- 设计规范（字体、间距、圆角、阴影）
- 组件示例
- 主题切换最佳实践
- 响应式设计指南

---

### 5. `demo.html`
交互式演示页面。

**用途**:
- 可视化展示所有 Design Tokens
- 测试 Light / Dark 主题切换
- 展示组件示例

**使用方法**:
```bash
# 直接在浏览器中打开
open demo.html

# 或使用本地服务器
npx serve .
```

---

## 🎨 设计系统概览

### 主色调
- **Primary**: 科技感蓝色 `#3b82f6`
- **Secondary**: 青色 `#06b6d4`

### 语义色
- **Success**: 绿色 `#22c55e`
- **Warning**: 橙色 `#f97316`
- **Error**: 红色 `#ef4444`

### 主题
- **Light Mode**: 白色背景 `#ffffff`
- **Dark Mode**: 深色背景 `#09090b`

---

## 🚀 快速开始

### Tailwind CSS 项目
```bash
# 1. 安装 Tailwind CSS
npm install -D tailwindcss postcss autoprefixer

# 2. 使用配置文件
cp tailwind.config.js your-project/

# 3. 在 CSS 中引入
@tailwind base;
@tailwind components;
@tailwind utilities;

# 4. 开始使用
<button class="bg-primary-500 hover:bg-primary-600 text-white px-6 py-3 rounded-lg">
  按钮
</button>
```

### 非 Tailwind 项目
```bash
# 1. 引入 CSS 变量文件
<link rel="stylesheet" href="design-tokens.css">

# 2. 使用 CSS 变量
<style>
  .button {
    background: var(--color-primary-500);
    padding: var(--spacing-3) var(--spacing-6);
  }
</style>
```

### Figma 设计
1. 安装 Figma Tokens 插件
2. 导入 `figma-tokens.json`
3. 在设计中引用 token
4. 切换主题预览效果

---

## 📚 相关资源

- [Tailwind CSS 官方文档](https://tailwindcss.com/)
- [Figma Tokens 插件](https://www.figma.com/community/plugin/843461159747178978/Figma-Tokens)
- [Inter 字体](https://rsms.me/inter/)
- [JetBrains Mono 字体](https://www.jetbrains.com/lp/mono/)

---

## 🔄 更新 Design Tokens

如需更新 Design Tokens:

1. **更新 Tailwind 配置**: 修改 `tailwind.config.js`
2. **更新 Figma Tokens**: 修改 `figma-tokens.json` 并在 Figma 中重新导入
3. **更新 CSS 变量**: 修改 `design-tokens.css`
4. **同步文档**: 更新 `README.md` 中的相关说明

---

## ✅ 检查清单

在使用 Design Tokens 前，确保:

- [ ] 已选择合适的使用方式（Tailwind / CSS 变量 / Figma）
- [ ] 已测试 Light / Dark 主题切换
- [ ] 已检查色彩对比度是否符合可访问性标准
- [ ] 已在不同屏幕尺寸下测试响应式效果
- [ ] 团队成员已了解如何使用 Design Tokens

---

## 📞 支持

如有问题或建议，请联系设计系统团队。
