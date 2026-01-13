<!-- src/components/Navbar.vue -->
<!-- 导航栏组件（Phase 1 - 无权限管理） -->
<!-- 小红书风格设计 -->

<template>
  <header class="navbar">
    <div class="navbar-container">
      <div class="navbar-logo">
        <router-link to="/list" class="logo-link">
          <div class="logo-icon">🎨</div>
          <h1>文缘智汇</h1>
        </router-link>
      </div>

      <nav class="navbar-nav">
        <router-link to="/list" class="nav-link" active-class="active">
          <span class="nav-icon">📷</span>
          <span>图像列表</span>
        </router-link>
        <router-link to="/upload" class="nav-link" active-class="active">
          <span class="nav-icon">✨</span>
          <span>上传图像</span>
        </router-link>
        <router-link to="/search" class="nav-link" active-class="active">
          <span class="nav-icon">🔍</span>
          <span>图像检索</span>
        </router-link>
      </nav>
    </div>
  </header>
</template>

<script setup lang="ts">
// Phase 1 不需要用户状态
</script>

<style scoped>
.navbar {
  background-color: var(--card-bg);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--border-color);
  padding: 0 20px;
  box-shadow: var(--shadow-sm);
  position: sticky;
  top: 0;
  z-index: 1000;
  transition: all 0.3s ease;
}

.navbar-container {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 64px;
}

.navbar-logo {
  display: flex;
  align-items: center;
}

.logo-link {
  display: flex;
  align-items: center;
  gap: 12px;
  text-decoration: none;
  transition: all 0.3s ease;
}

.logo-link:hover {
  transform: scale(1.02);
}

.logo-icon {
  font-size: 28px;
  line-height: 1;
}

.navbar-logo h1 {
  font-size: 22px;
  margin: 0;
  color: var(--text-primary);
  font-weight: 600;
  letter-spacing: 0.5px;
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.navbar-nav {
  display: flex;
  gap: 4px;
  align-items: center;
}

.nav-link {
  color: var(--text-secondary);
  text-decoration: none;
  padding: 8px 16px;
  border-radius: var(--radius-lg);
  transition: all 0.3s ease;
  font-size: 15px;
  display: flex;
  align-items: center;
  gap: 6px;
  position: relative;
}

.nav-icon {
  font-size: 16px;
  line-height: 1;
}

.nav-link:hover {
  background-color: rgba(255, 36, 66, 0.05);
  color: var(--primary-color);
  transform: translateY(-1px);
}

.nav-link.active {
  background-color: rgba(255, 36, 66, 0.1);
  color: var(--primary-color);
  font-weight: 500;
}

.nav-link.active::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 3px;
  background: linear-gradient(90deg, var(--primary-color), var(--secondary-color));
  border-radius: 2px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .navbar {
    padding: 0 16px;
  }

  .navbar-container {
    height: auto;
    padding: 12px 0;
    flex-direction: column;
    gap: 12px;
  }

  .navbar-logo h1 {
    font-size: 18px;
  }

  .logo-icon {
    font-size: 24px;
  }

  .navbar-nav {
    width: 100%;
    justify-content: center;
    gap: 2px;
    flex-wrap: wrap;
  }

  .nav-link {
    padding: 6px 12px;
    font-size: 13px;
    border-radius: var(--radius-md);
  }

  .nav-icon {
    font-size: 14px;
  }

  .nav-link.active::after {
    display: none;
  }
}
</style>
