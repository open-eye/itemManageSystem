# 物品管理系统 - Design Tokens

科技感蓝色系设计系统，包含 Light / Dark 双主题支持。

## 📁 文件结构

```
design-tokens/
├── tailwind.config.js      # Tailwind CSS 配置文件
├── figma-tokens.json       # Figma Tokens 插件可导入的 JSON
└── README.md               # 使用文档
```

## 🎨 设计系统概览

### 主色调 - 科技感蓝色系

- **Primary (主色)**: `#3b82f6` (蓝色 500) - 核心品牌色
- **Secondary (辅助色)**: `#06b6d4` (青色 500) - 辅助强调色

### 语义色

- **Success (成功)**: `#22c55e` (绿色 500)
- **Warning (警告)**: `#f97316` (橙色 500)
- **Error (错误)**: `#ef4444` (红色 500)

### 中性色

- 灰度色阶从 `#fafafa` (最浅) 到 `#09090b` (最深)
- Light Mode 背景: `#ffffff`
- Dark Mode 背景: `#09090b`

## 🚀 Tailwind CSS 使用指南

### 安装

```bash
npm install -D tailwindcss postcss autoprefixer
npx tailwindcss init -p
```

### 配置

将 `tailwind.config.js` 复制到项目根目录，或将其内容合并到现有配置中。

### 使用示例

```jsx
// 按钮 - Primary
<button className="bg-primary-500 hover:bg-primary-600 text-white px-6 py-3 rounded-lg shadow-glow transition-all">
  主要按钮
</button>

// 按钮 - Secondary
<button className="bg-secondary-500 hover:bg-secondary-600 text-white px-6 py-3 rounded-lg">
  次要按钮
</button>

// 卡片 - Light Mode
<div className="bg-white dark:bg-dark-surface-default border border-border-default dark:border-dark-border-default rounded-xl shadow-md dark:shadow-dark-md p-6">
  <h3 className="text-text-primary dark:text-dark-text-primary text-heading-4 mb-2">
    卡片标题
  </h3>
  <p className="text-text-secondary dark:text-dark-text-secondary text-body">
    卡片内容描述
  </p>
</div>

// 输入框
<input
  type="text"
  className="border border-border-default dark:border-dark-border-default
             focus:border-primary-500 dark:focus:border-primary-400
             bg-white dark:bg-dark-surface-default
             text-text-primary dark:text-dark-text-primary
             rounded-lg px-4 py-2 text-body"
/>

// 状态标签
<span className="bg-success-500 text-white px-3 py-1 rounded-full text-label">
  成功
</span>
<span className="bg-warning-500 text-white px-3 py-1 rounded-full text-label">
  警告
</span>
<span className="bg-error-500 text-white px-3 py-1 rounded-full text-label">
  错误
</span>
```

### Dark Mode 切换

```jsx
// 在 HTML 根元素添加 class="dark" 启用 Dark Mode
<html className="dark">
  {/* 页面内容 */}
</html>

// 或使用 JavaScript 切换
const toggleDarkMode = () => {
  document.documentElement.classList.toggle('dark')
}
```

## 🎯 Figma Tokens 使用指南

### 导入到 Figma

1. 安装 **Figma Tokens** 插件
   - 在 Figma 中按 `/` 搜索 "Figma Tokens"
   - 安装由 **Tokens Studio** 开发的插件

2. 导入 tokens
   - 打开 Figma 文件
   - 运行 Figma Tokens 插件
   - 点击 "Load" 或 "Import"
   - 选择 `figma-tokens.json` 文件
   - 点击 "Confirm" 确认导入

3. 应用主题
   - 在插件面板中切换 **Light** 或 **Dark** 主题
   - 主题会自动更新所有引用了 token 的设计元素

### Figma 中使用 Token

```text
颜色引用示例:
- 主色: {colors.primary.500}
- 成功色: {colors.success.500}
- 文本色: {text.primary}

间距引用示例:
- 小间距: {spacing.2}  (8px)
- 中间距: {spacing.4}  (16px)
- 大间距: {spacing.8}  (32px)

圆角引用示例:
- 小圆角: {borderRadius.md}  (6px)
- 中圆角: {borderRadius.lg}  (8px)
- 大圆角: {borderRadius.xl}  (12px)
```

## 📐 设计规范

### 字体系统

```text
字体家族:
- Sans-serif: Inter (主要)
- Monospace: JetBrains Mono (代码)

字体大小:
- Display 1: 72px / 4.5rem (展示标题)
- Heading 1: 36px / 2.25rem (一级标题)
- Heading 2: 30px / 1.875rem (二级标题)
- Heading 3: 24px / 1.5rem (三级标题)
- Body: 16px / 1rem (正文)
- Body Sm: 14px / 0.875rem (小正文)
- Label: 14px / 0.875rem (标签)

字重:
- Regular: 400
- Medium: 500
- Semibold: 600
- Bold: 700
```

### 间距系统

```text
基础单位: 4px

间距阶梯:
- 0: 0px
- 1: 4px   (0.25rem)
- 2: 8px   (0.5rem)
- 3: 12px  (0.75rem)
- 4: 16px  (1rem)
- 5: 20px  (1.25rem)
- 6: 24px  (1.5rem)
- 8: 32px  (2rem)
- 10: 40px (2.5rem)
- 12: 48px (3rem)
- 16: 64px (4rem)
```

### 圆角系统

```text
- sm: 2px   (微小圆角)
- default: 4px   (默认圆角)
- md: 6px   (中等圆角)
- lg: 8px   (大圆角)
- xl: 12px  (超大圆角)
- 2xl: 16px (特大圆角)
- 3xl: 24px (巨大圆角)
- full: 9999px (完全圆形)
```

### 阴影系统

```text
Light Mode:
- xs: 微小阴影
- sm: 小阴影
- md: 中等阴影 (默认)
- lg: 大阴影
- xl: 超大阴影
- 2xl: 特大阴影
- glow: 科技感发光效果

Dark Mode:
- dark-xs 到 dark-2xl (更深的阴影)
```

## 🎨 组件示例

### Button (按钮)

```jsx
// Primary Button
className="
  bg-primary-500
  hover:bg-primary-600
  active:bg-primary-700
  text-white
  px-6 py-3
  rounded-lg
  shadow-md hover:shadow-lg
  transition-all
  duration-200
"

// Secondary Button
className="
  bg-secondary-500
  hover:bg-secondary-600
  text-white
  px-6 py-3
  rounded-lg
"

// Ghost Button
className="
  bg-transparent
  hover:bg-primary-50
  text-primary-600
  px-6 py-3
  rounded-lg
  border border-primary-500
"
```

### Card (卡片)

```jsx
className="
  bg-white
  dark:bg-dark-surface-default
  border
  border-border-default
  dark:border-dark-border-default
  rounded-xl
  shadow-md
  dark:shadow-dark-md
  p-6
  hover:shadow-lg
  transition-shadow
"
```

### Input (输入框)

```jsx
className="
  w-full
  bg-white
  dark:bg-dark-surface-default
  border
  border-border-default
  dark:border-dark-border-default
  rounded-lg
  px-4
  py-3
  text-body
  text-text-primary
  dark:text-dark-text-primary
  placeholder:text-text-tertiary
  focus:outline-none
  focus:border-primary-500
  dark:focus:border-primary-400
  transition-colors
"
```

### Badge (徽章)

```jsx
// Success Badge
className="
  bg-success-500
  text-white
  px-3
  py-1
  rounded-full
  text-label-sm
  font-medium
"

// Warning Badge
className="
  bg-warning-500
  text-white
  px-3
  py-1
  rounded-full
  text-label-sm
"
```

## 🔄 主题切换最佳实践

### CSS 变量方案 (推荐)

```css
/* 在 CSS 中定义变量 */
:root {
  --color-bg: #ffffff;
  --color-text: #18181b;
}

.dark {
  --color-bg: #09090b;
  --color-text: #fafafa;
}

/* 使用变量 */
.my-component {
  background-color: var(--color-bg);
  color: var(--color-text);
}
```

### React 主题切换

```jsx
import { useState, useEffect } from 'react'

function ThemeToggle() {
  const [isDark, setIsDark] = useState(false)

  useEffect(() => {
    // 检查系统主题偏好
    const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
    setIsDark(prefersDark)
  }, [])

  const toggleTheme = () => {
    setIsDark(!isDark)
    document.documentElement.classList.toggle('dark')
  }

  return (
    <button onClick={toggleTheme}>
      {isDark ? '🌞 切换到亮色模式' : '🌙 切换到暗色模式'}
    </button>
  )
}
```

## 📱 响应式设计

### 断点系统

```text
- sm: 640px   (手机横屏)
- md: 768px   (平板竖屏)
- lg: 1024px  (平板横屏/小笔记本)
- xl: 1280px  (桌面)
- 2xl: 1536px (大桌面)
- 3xl: 1920px (超大屏幕)
```

### 响应式示例

```jsx
<div className="
  grid
  grid-cols-1
  sm:grid-cols-2
  md:grid-cols-3
  lg:grid-cols-4
  gap-4
  md:gap-6
  lg:gap-8
">
  {/* 内容 */}
</div>
```

## 🛠 工具推荐

### VS Code 插件

- **Tailwind CSS IntelliSense** - Tailwind 类名自动补全
- **Tailwind CSS Fold** - 折叠长类名
- **Color Highlight** - 高亮显示颜色值

### Figma 插件

- **Figma Tokens** - Design Token 管理
- **Tailwind CSS Color Generator** - 从 Tailwind 生成 Figma 色板
- **Theme UI** - 主题切换预览

## 📚 相关资源

- [Tailwind CSS 官方文档](https://tailwindcss.com/)
- [Figma Tokens 插件](https://www.figma.com/community/plugin/843461159747178978/Figma-Tokens)
- [Inter 字体](https://rsms.me/inter/)
- [JetBrains Mono 字体](https://www.jetbrains.com/lp/mono/)

## 🎯 设计原则

1. **一致性**: 使用统一的 Design Token，确保视觉一致性
2. **可访问性**: 色彩对比度符合 WCAG 2.1 AA 标准
3. **响应式**: 移动端优先，适配各种屏幕尺寸
4. **性能**: 优化 CSS 输出，减少不必要的样式
5. **可维护性**: 使用语义化的 Token 名称，便于团队协作

## 📝 更新日志

### v1.0.0 (2026-03-11)
- ✨ 初始版本发布
- 🎨 定义科技感蓝色系主色调
- 🌗 支持 Light / Dark 双主题
- 📦 提供 Tailwind CSS 和 Figma Tokens 配置
- 📚 完善使用文档和示例
