<template>
  <section class="hero">
    <div class="hero-bg"></div>
    <div class="container hero-content">
      <div class="hero-badge">v1.0.0 已发布</div>
      <img src="/logo.svg" alt="Timer Logo" class="hero-logo" />
      <h1 class="hero-title">Timer</h1>
      <p class="hero-desc">
        一款简洁高效的个人时间管理工具<br />
        帮助你专注做事、管理待办、养成好习惯
      </p>
      <div class="hero-actions">
        <a href="#download" class="btn btn-primary">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
            <polyline points="7 10 12 15 17 10" />
            <line x1="12" y1="15" x2="12" y2="3" />
          </svg>
          立即下载
        </a>
        <a href="#features" class="btn btn-outline">了解更多</a>
      </div>
      <div class="hero-platforms">
        <span>支持</span>
        <span class="platform-tag">Android</span>
        <span class="platform-tag">iOS</span>
        <span class="platform-tag">Windows</span>
        <span class="platform-tag">macOS</span>
        <span class="platform-tag">Linux</span>
        <span class="platform-tag">Web</span>
      </div>
    </div>
  </section>
</template>

<style scoped>
.hero {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  padding: 80px 0 60px;
}

.hero-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(160deg, #f0edff 0%, #e8f0fe 50%, #f8f9fe 100%);
  z-index: 0;
}

.hero-bg::after {
  content: '';
  position: absolute;
  width: 600px;
  height: 600px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(108, 99, 255, 0.08), transparent 70%);
  top: -100px;
  right: -100px;
}

.hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.hero-badge {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 20px;
  background: rgba(108, 99, 255, 0.1);
  color: var(--color-primary);
  font-size: 0.85rem;
  font-weight: 600;
  margin-bottom: 28px;
}

.hero-logo {
  width: 140px;
  height: 140px;
  margin-bottom: 24px;
  filter: drop-shadow(0 8px 24px rgba(108, 99, 255, 0.2));
  animation: float 6s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-12px); }
}

.hero-title {
  font-size: 3.5rem;
  font-weight: 800;
  background: var(--color-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 16px;
  letter-spacing: -0.02em;
}

.hero-desc {
  font-size: 1.2rem;
  color: var(--color-text-secondary);
  line-height: 1.8;
  margin-bottom: 36px;
}

.hero-actions {
  display: flex;
  gap: 16px;
  margin-bottom: 32px;
}

.btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 14px 32px;
  border-radius: var(--radius-md);
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition);
  border: none;
}

.btn-primary {
  background: var(--color-gradient);
  color: #fff;
  box-shadow: 0 4px 16px rgba(108, 99, 255, 0.3);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(108, 99, 255, 0.4);
}

.btn-outline {
  background: var(--color-surface);
  color: var(--color-primary);
  border: 2px solid rgba(108, 99, 255, 0.2);
}

.btn-outline:hover {
  border-color: var(--color-primary);
  transform: translateY(-2px);
}

.hero-platforms {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: center;
  color: var(--color-text-light);
  font-size: 0.85rem;
}

.platform-tag {
  padding: 3px 10px;
  border-radius: 6px;
  background: rgba(108, 99, 255, 0.06);
  color: var(--color-text-secondary);
  font-weight: 500;
}

@media (max-width: 768px) {
  .hero {
    padding: 100px 0 40px;
    min-height: auto;
  }
  .hero-logo {
    width: 100px;
    height: 100px;
  }
  .hero-title {
    font-size: 2.4rem;
  }
  .hero-desc {
    font-size: 1rem;
  }
  .hero-actions {
    flex-direction: column;
    width: 100%;
    padding: 0 20px;
  }
  .btn {
    justify-content: center;
  }
}
</style>
