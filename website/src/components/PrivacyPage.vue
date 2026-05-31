<template>
  <div class="privacy-page">
    <div class="privacy-header">
      <div class="container header-inner">
        <button class="back-btn" @click="$emit('back')">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="15 18 9 12 15 6" />
          </svg>
          返回
        </button>
        <h1 class="header-title">隐私政策</h1>
      </div>
    </div>
    <div class="container privacy-content">
      <p class="update-date">更新日期：2025年5月1日 &nbsp;|&nbsp; 生效日期：2025年5月1日</p>

      <div class="intro-card">
        <p>Timer（以下简称"我们"）非常重视你的隐私保护。本隐私政策旨在向你说明我们如何收集、使用、存储和保护你的个人信息。请在使用我们的服务前仔细阅读本政策。</p>
      </div>

      <section v-for="s in sections" :key="s.title" class="policy-section">
        <h2 class="section-heading">{{ s.title }}</h2>
        <ol class="policy-list">
          <li v-for="item in s.items" :key="item">{{ item }}</li>
        </ol>
      </section>
    </div>
  </div>
</template>

<script setup>
defineEmits(['back'])

const sections = [
  {
    title: '一、我们收集的信息',
    items: [
      '账号信息：注册时提供的手机号码，用于账号创建和登录验证。',
      '待办与打卡数据：你创建的待办事项、打卡任务及完成记录，用于提供核心服务。',
      '设备信息：设备型号、操作系统版本、唯一设备标识符，用于保障服务安全和兼容性。',
      '使用数据：功能使用频率、操作日志等，用于优化产品体验。',
      '通知权限：用于发送待办提醒和打卡提醒通知。'
    ]
  },
  {
    title: '二、信息的使用目的',
    items: [
      '为你提供待办管理、专注计时、每日打卡等核心功能。',
      '验证身份并保护账号安全。',
      '发送服务相关的通知和提醒。',
      '分析和改进我们的产品与服务体验。',
      '预防和处理安全风险及欺诈行为。'
    ]
  },
  {
    title: '三、信息的存储与保护',
    items: [
      '你的数据存储在安全的云服务器中，传输过程采用加密协议（HTTPS）。',
      '我们采取业界标准的安全措施保护你的个人信息，包括数据加密、访问控制和安全审计。',
      '你的个人信息存储期限为账号存续期间，注销账号后我们将在30天内删除或匿名化处理你的数据。'
    ]
  },
  {
    title: '四、信息的共享与披露',
    items: [
      '未经你的明确同意，我们不会向第三方出售、出租或交换你的个人信息。',
      '在以下情形中，我们可能会依法共享你的信息：法律法规要求、政府机关依法要求、保护我们或公众的合法权益。',
      '如发生合并、收购或资产出售，你的信息可能作为交易的一部分被转移，我们会继续遵循本隐私政策的保护标准。'
    ]
  },
  {
    title: '五、你的权利',
    items: [
      '查阅与导出：你可以随时查阅和导出你的个人数据。',
      '更正与更新：你可以随时修改账号信息和内容数据。',
      '删除：你可以删除特定的待办、打卡记录等数据。',
      '注销账号：你可以申请注销账号，注销后数据将被不可恢复地删除。',
      '撤回同意：你可以随时撤回对特定功能的授权同意。'
    ]
  },
  {
    title: '六、未成年人保护',
    items: [
      '我们非常重视对未成年人个人信息的保护。如果你是未满18周岁的未成年人，请在监护人的陪同下阅读本政策并使用我们的服务。',
      '我们不会主动收集未成年人的个人信息。如发现在未获得监护人同意的情况下收集了未成年人信息，我们会尽快删除相关数据。'
    ]
  },
  {
    title: '七、隐私政策的更新',
    items: [
      '我们可能会不时更新本隐私政策。更新后的政策将在应用内发布，并标注生效日期。',
      '对于重大变更，我们会通过应用内通知或其他方式提醒你。继续使用我们的服务即表示你同意更新后的隐私政策。'
    ]
  },
  {
    title: '八、联系我们',
    items: [
      '如果你对本隐私政策有任何疑问、意见或建议，请通过以下方式联系我们：',
      '邮箱：privacy@timer-app.com',
      '我们将在15个工作日内回复你的请求。'
    ]
  }
]
</script>

<style scoped>
.privacy-page {
  min-height: 100vh;
  background: var(--color-bg);
}

.privacy-header {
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

.privacy-content {
  padding: 32px 24px 80px;
  max-width: 780px;
}

.update-date {
  font-size: 0.85rem;
  color: var(--color-text-light);
  margin-bottom: 24px;
}

.intro-card {
  background: rgba(108, 99, 255, 0.05);
  border-radius: var(--radius-md);
  padding: 20px;
  margin-bottom: 36px;
  font-size: 0.95rem;
  color: var(--color-text-secondary);
  line-height: 1.8;
}

.policy-section {
  margin-bottom: 32px;
}

.section-heading {
  font-size: 1.1rem;
  font-weight: 700;
  margin-bottom: 14px;
  color: var(--color-text);
}

.policy-list {
  list-style: none;
  counter-reset: none;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.policy-list li {
  font-size: 0.95rem;
  color: var(--color-text-secondary);
  line-height: 1.8;
  padding-left: 28px;
  position: relative;
}

.policy-list li::before {
  content: '';
  position: absolute;
  left: 8px;
  top: 11px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--color-gradient);
}

@media (max-width: 640px) {
  .privacy-content {
    padding: 24px 16px 60px;
  }
}
</style>
