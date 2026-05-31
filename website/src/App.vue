<template>
  <div id="page">
    <template v-if="currentPage === 'privacy'">
      <PrivacyPage @back="currentPage = 'home'" />
    </template>
    <template v-else-if="currentPage === 'changelog'">
      <ChangelogPage @back="currentPage = 'home'" />
    </template>
    <template v-else>
      <nav class="navbar">
        <div class="container nav-inner">
          <a href="#" class="nav-brand">
            <img src="/logo.svg" alt="Timer" class="nav-logo" />
            <span class="nav-name">Timer</span>
          </a>
          <div class="nav-links">
            <a href="#features">功能</a>
            <a href="#download">下载</a>
            <a href="#" @click.prevent="currentPage = 'changelog'">变更日志</a>
            <a href="mailto:support@timer-app.com">联系我们</a>
          </div>
        </div>
      </nav>
      <HeroSection />
      <FeaturesSection />
      <DownloadSection />
      <FooterSection @navigate-privacy="currentPage = 'privacy'" />
    </template>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import HeroSection from './components/HeroSection.vue'
import FeaturesSection from './components/FeaturesSection.vue'
import DownloadSection from './components/DownloadSection.vue'
import FooterSection from './components/FooterSection.vue'
import PrivacyPage from './components/PrivacyPage.vue'
import ChangelogPage from './components/ChangelogPage.vue'

const currentPage = ref('home')
</script>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(108, 99, 255, 0.08);
}

.nav-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
}

.nav-brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.nav-logo {
  width: 36px;
  height: 36px;
}

.nav-name {
  font-size: 1.25rem;
  font-weight: 700;
  background: var(--color-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.nav-links {
  display: flex;
  gap: 28px;
}

.nav-links a {
  font-size: 0.95rem;
  color: var(--color-text-secondary);
  transition: color var(--transition);
  font-weight: 500;
}

.nav-links a:hover {
  color: var(--color-primary);
}

@media (max-width: 640px) {
  .nav-links {
    gap: 16px;
  }
  .nav-links a {
    font-size: 0.85rem;
  }
}
</style>
