<template>
  <section id="download" class="download">
    <div class="container">
      <h2 class="section-title">下载 <span class="gradient-text">Timer</span></h2>
      <p class="section-subtitle">支持全平台，随时随地管理你的时间</p>

      <div class="version-banner">
        <span class="version-label">当前版本</span>
        <span class="version-number">v1.0.0</span>
        <span class="version-date">2025 年发布</span>
      </div>

      <div class="download-grid">
        <div v-for="p in platforms" :key="p.name" class="download-card">
          <div class="download-icon" v-html="p.icon"></div>
          <div class="download-info">
            <h3 class="download-name">{{ p.name }}</h3>
            <p class="download-meta">{{ p.meta }}</p>
          </div>
          <a :href="p.href" class="download-btn" :class="{ primary: p.primary }">
            {{ p.btn }}
          </a>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
const platforms = [
  {
    name: 'Android',
    meta: 'APK · Android 8.0+',
    btn: '下载 APK',
    primary: true,
    href: '#',
    icon: `<svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
      <path d="M5 16V8a4 4 0 0 1 4-4h6a4 4 0 0 1 4 4v8"/><line x1="3" y1="16" x2="21" y2="16"/>
      <line x1="7" y1="20" x2="7" y2="16"/><line x1="17" y1="20" x2="17" y2="16"/>
      <circle cx="8" cy="6" r="1" fill="currentColor"/><circle cx="16" cy="6" r="1" fill="currentColor"/>
      <path d="M8 2l1 2M16 2l-1 2"/>
    </svg>`
  },
  {
    name: 'iOS',
    meta: 'App Store · iOS 15.0+',
    btn: 'App Store',
    primary: true,
    href: '#',
    icon: `<svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
      <path d="M18.71 19.5c-.83 1.24-1.71 2.45-3.05 2.47-1.34.03-1.77-.79-3.29-.79-1.53 0-2 .77-3.27.82-1.31.05-2.3-1.32-3.14-2.53C4.25 17 2.94 12.45 4.7 9.39c.87-1.52 2.43-2.48 4.12-2.51 1.28-.02 2.5.87 3.29.87.78 0 2.26-1.07 3.8-.91.65.03 2.47.26 3.64 1.98-.09.06-2.17 1.28-2.15 3.81.03 3.02 2.65 4.03 2.68 4.04-.03.07-.42 1.44-1.38 2.83"/>
      <path d="M13 3.5c.73-.83 1.94-1.46 2.94-1.5.13 1.17-.34 2.35-1.04 3.19-.69.85-1.83 1.51-2.95 1.42-.15-1.15.41-2.35 1.05-3.11z"/>
    </svg>`
  },
  {
    name: 'Windows',
    meta: 'MSI · Windows 10+',
    btn: '下载 MSI',
    primary: false,
    href: '#',
    icon: `<svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
      <rect x="2" y="2" width="9" height="9" rx="1"/><rect x="13" y="2" width="9" height="9" rx="1"/>
      <rect x="2" y="13" width="9" height="9" rx="1"/><rect x="13" y="13" width="9" height="9" rx="1"/>
    </svg>`
  },
  {
    name: 'macOS',
    meta: 'DMG · macOS 12+',
    btn: '下载 DMG',
    primary: false,
    href: '#',
    icon: `<svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
      <path d="M12 2C8 2 6 5 6 8c0 4 2 7 6 12 4-5 6-8 6-12 0-3-2-6-6-6z"/>
      <path d="M9 8c0-2 1.5-3 3-3"/>
    </svg>`
  },
  {
    name: 'Linux',
    meta: 'DEB · Ubuntu 20.04+',
    btn: '下载 DEB',
    primary: false,
    href: '#',
    icon: `<svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
      <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2z"/>
      <path d="M12 6v6l4 2"/>
    </svg>`
  },
  {
    name: 'Web',
    meta: '在线使用 · 无需安装',
    btn: '立即使用',
    primary: false,
    href: '#',
    icon: `<svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
      <circle cx="12" cy="12" r="10"/><line x1="2" y1="12" x2="22" y2="12"/>
      <path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/>
    </svg>`
  }
]
</script>

<style scoped>
.download {
  padding: 100px 0;
  background: linear-gradient(180deg, var(--color-bg) 0%, #f0edff 100%);
}

.version-banner {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 40px;
  padding: 12px 28px;
  background: var(--color-surface);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  width: fit-content;
  margin-left: auto;
  margin-right: auto;
}

.version-label {
  font-size: 0.85rem;
  color: var(--color-text-light);
}

.version-number {
  font-size: 1.1rem;
  font-weight: 700;
  background: var(--color-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.version-date {
  font-size: 0.85rem;
  color: var(--color-text-light);
}

.download-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.download-card {
  background: var(--color-surface);
  border-radius: var(--radius-lg);
  padding: 28px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 12px;
  box-shadow: var(--shadow-card);
  transition: all var(--transition);
  border: 1px solid transparent;
}

.download-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-card-hover);
  border-color: rgba(108, 99, 255, 0.12);
}

.download-icon {
  width: 52px;
  height: 52px;
  border-radius: var(--radius-sm);
  background: linear-gradient(135deg, #6C63FF12, #3B82F612);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-primary);
}

.download-info {
  flex: 1;
}

.download-name {
  font-size: 1.1rem;
  font-weight: 700;
  margin-bottom: 4px;
}

.download-meta {
  font-size: 0.8rem;
  color: var(--color-text-light);
}

.download-btn {
  display: inline-block;
  padding: 10px 24px;
  border-radius: var(--radius-sm);
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition);
  background: #f3f4f6;
  color: var(--color-text-secondary);
  border: none;
}

.download-btn.primary {
  background: var(--color-gradient);
  color: #fff;
  box-shadow: 0 2px 8px rgba(108, 99, 255, 0.2);
}

.download-btn:hover {
  transform: translateY(-1px);
}

.download-btn.primary:hover {
  box-shadow: 0 4px 16px rgba(108, 99, 255, 0.3);
}

@media (max-width: 768px) {
  .download {
    padding: 60px 0;
  }
  .download-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .download-grid {
    grid-template-columns: 1fr;
  }
  .download-card {
    flex-direction: row;
    text-align: left;
    padding: 20px;
  }
  .download-btn {
    white-space: nowrap;
  }
}
</style>
