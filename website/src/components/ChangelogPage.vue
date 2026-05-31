<template>
  <div class="changelog-page">
    <div class="changelog-header">
      <div class="container header-inner">
        <button class="back-btn" @click="$emit('back')">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="15 18 9 12 15 6" />
          </svg>
          返回
        </button>
        <h1 class="header-title">变更日志</h1>
      </div>
    </div>
    <div class="container changelog-content">
      <div class="timeline">
        <div v-for="(release, i) in releases" :key="release.version" class="timeline-item">
          <div class="timeline-dot" :class="{ latest: i === 0 }"></div>
          <div class="timeline-card">
            <div class="card-header">
              <span class="version-tag" :class="{ latest: i === 0 }">{{ release.version }}</span>
              <span v-if="i === 0" class="latest-badge">最新</span>
              <span class="release-date">{{ release.date }}</span>
            </div>
            <div v-for="group in release.groups" :key="group.label" class="change-group">
              <h3 class="group-label" :style="{ color: group.color }">{{ group.label }}</h3>
              <ul class="change-list">
                <li v-for="item in group.items" :key="item">{{ item }}</li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
defineEmits(['back'])

const releases = [
  {
    version: 'v1.0.0',
    date: '2025-05-01',
    groups: [
      {
        label: '新功能',
        color: '#10B981',
        items: [
          '待办管理：创建、完成、删除待办事项',
          '日历视图：按日期查看和管理待办',
          '每日打卡：自定义打卡任务，支持多种周期模式（每天/工作日/节假日/自定义）',
          '打卡日历：查看历史打卡记录',
          '专注模式：番茄钟（25分钟倒计时）与正计时秒表',
          '动画进度环：实时展示计时进度',
          '用户登录：手机号 + 验证码登录，支持本机号码一键登录',
          '用户注册：手机号注册新账号',
          '个性化设置：6 种主题色、深色模式切换',
          '通知管理：待办到期提醒推送',
          '用户反馈：问题反馈与功能建议提交',
          '隐私政策：完整的隐私保护说明'
        ]
      },
      {
        label: '支持平台',
        color: '#6C63FF',
        items: [
          'Android（APK 安装包）',
          'iOS（App Store）',
          'Windows（MSI 安装包）',
          'macOS（DMG 安装包）',
          'Linux（DEB 安装包）',
          'Web（在线使用）'
        ]
      },
      {
        label: '技术栈',
        color: '#F59E0B',
        items: [
          'Kotlin Multiplatform 跨平台开发',
          'Jetpack Compose UI 框架',
          'Vite + Vue 3 官网'
        ]
      }
    ]
  }
]
</script>

<style scoped>
.changelog-page {
  min-height: 100vh;
  background: var(--color-bg);
}

.changelog-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(108, 99, 255, 0.08);
}

.header-inner {
  display: flex;
  align-items: center;
  gap: 16px;
  height: 64px;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border: none;
  background: transparent;
  color: var(--color-primary);
  font-size: 0.95rem;
  font-weight: 500;
  cursor: pointer;
  border-radius: var(--radius-sm);
  transition: background var(--transition);
}

.back-btn:hover {
  background: rgba(108, 99, 255, 0.08);
}

.header-title {
  font-size: 1.15rem;
  font-weight: 700;
}

.changelog-content {
  padding: 48px 24px 80px;
  max-width: 720px;
}

.timeline {
  position: relative;
  padding-left: 28px;
}

.timeline::before {
  content: '';
  position: absolute;
  left: 7px;
  top: 8px;
  bottom: 8px;
  width: 2px;
  background: linear-gradient(180deg, #6C63FF, #3B82F6, #e5e7eb);
  border-radius: 2px;
}

.timeline-item {
  position: relative;
  margin-bottom: 36px;
}

.timeline-item:last-child {
  margin-bottom: 0;
}

.timeline-dot {
  position: absolute;
  left: -28px;
  top: 8px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #e5e7eb;
  border: 3px solid #fff;
  box-shadow: 0 0 0 2px #e5e7eb;
}

.timeline-dot.latest {
  background: var(--color-primary);
  box-shadow: 0 0 0 2px var(--color-primary), 0 0 12px rgba(108, 99, 255, 0.3);
}

.timeline-card {
  background: var(--color-surface);
  border-radius: var(--radius-lg);
  padding: 28px;
  box-shadow: var(--shadow-card);
  border: 1px solid transparent;
  transition: all var(--transition);
}

.timeline-card:hover {
  border-color: rgba(108, 99, 255, 0.1);
  box-shadow: var(--shadow-card-hover);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.version-tag {
  font-size: 1.2rem;
  font-weight: 800;
  color: var(--color-text);
}

.version-tag.latest {
  background: var(--color-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.latest-badge {
  padding: 3px 10px;
  border-radius: 12px;
  background: rgba(108, 99, 255, 0.1);
  color: var(--color-primary);
  font-size: 0.75rem;
  font-weight: 600;
}

.release-date {
  font-size: 0.85rem;
  color: var(--color-text-light);
  margin-left: auto;
}

.change-group {
  margin-bottom: 18px;
}

.change-group:last-child {
  margin-bottom: 0;
}

.group-label {
  font-size: 0.9rem;
  font-weight: 700;
  margin-bottom: 10px;
}

.change-list {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.change-list li {
  font-size: 0.9rem;
  color: var(--color-text-secondary);
  line-height: 1.6;
  padding-left: 20px;
  position: relative;
}

.change-list li::before {
  content: '';
  position: absolute;
  left: 4px;
  top: 9px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #d1d5db;
}

@media (max-width: 640px) {
  .changelog-content {
    padding: 32px 16px 60px;
  }
  .timeline-card {
    padding: 20px;
  }
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 6px;
  }
  .release-date {
    margin-left: 0;
  }
}
</style>
