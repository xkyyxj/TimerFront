<template>
  <footer class="footer">
    <div class="container footer-inner">
      <div class="footer-brand">
        <img src="/logo.svg" alt="Timer" class="footer-logo" />
        <span class="footer-name">Timer</span>
      </div>
      <div class="footer-links">
        <a href="#features">功能介绍</a>
        <a href="#download">下载</a>
        <a href="mailto:support@timer-app.com">联系我们</a>
        <a href="#" @click.prevent="$emit('navigate-privacy')">隐私政策</a>
      </div>
      <div class="footer-copy">
        Copyright 2025 Timer Team. All rights reserved.
      </div>
    </div>
  </footer>
</template>

<style scoped>
.footer {
  padding: 48px 0 32px;
  border-top: 1px solid rgba(108, 99, 255, 0.08);
}

.footer-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}

.footer-brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.footer-logo {
  width: 32px;
  height: 32px;
}

.footer-name {
  font-size: 1.15rem;
  font-weight: 700;
  background: var(--color-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.footer-links {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
  justify-content: center;
}

.footer-links a {
  font-size: 0.9rem;
  color: var(--color-text-secondary);
  transition: color var(--transition);
}

.footer-links a:hover {
  color: var(--color-primary);
}

.footer-copy {
  font-size: 0.8rem;
  color: var(--color-text-light);
}
</style>
