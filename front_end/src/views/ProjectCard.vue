<template>
  <div class="project-card" @click="navigateToProject(project.id)">
    <div class="card-header">
      <div class="status-badge" :class="project.status ? `status-${project.status.toLowerCase()}` : ''">
        {{ project.status || '未知状态' }}
      </div>
      <div class="priority-badge" :class="project.priority ? `priority-${project.priority.toLowerCase()}` : ''">
        {{ project.priority || '未知优先级' }}
      </div>
    </div>
    <div class="card-body">
      <h3 class="project-title">{{ project.name || '未命名项目' }}</h3>
      <p class="project-description">{{ project.description || '无描述' }}</p>
      <div class="project-meta">
        <div class="meta-item">
          <i class="fas fa-calendar-alt"></i>
          <span>{{ formatDate(project.startDate) }} - {{ formatDate(project.endDate) }}</span>
        </div>
        <!-- Project.java 无 team 字段，显示固定文本 -->
        <div class="meta-item">
          <i class="fas fa-users"></i>
          <span>无团队信息</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ProjectCard',
  props: {
    project: {
      type: Object,
      required: true,
    },
  },
  methods: {
    formatDate(dateString) {
      if (!dateString) return '未设置';
      const date = new Date(dateString);
      return date.toLocaleDateString('zh-CN');
    },
    navigateToProject(projectId) {
      this.$router.push(`/projects/${projectId}`);
    },
  },
};
</script>

<style scoped>
.project-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s;
}
.project-card:hover {
  transform: translateY(-4px);
}
.card-header {
  display: flex;
  justify-content: space-between;
  padding: 15px;
  background-color: #f9f9f9;
  border-bottom: 1px solid #eee;
}
.status-badge,
.priority-badge {
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 12px;
  font-weight: 500;
}
.status-pending {
  background-color: #ffecb3;
  color: #ffa000;
}
.status-inprogress {
  background-color: #bbdefb;
  color: #1976d2;
}
.status-completed {
  background-color: #c8e6c9;
  color: #388e3c;
}
.priority-high {
  background-color: #ffcdd2;
  color: #c62828;
}
.priority-medium {
  background-color: #fff9c4;
  color: #fbc02d;
}
.priority-low {
  background-color: #dcedc8;
  color: #689f38;
}
.card-body {
  padding: 15px;
}
.project-title {
  margin-top: 0;
  margin-bottom: 10px;
}
.project-description {
  color: #666;
  margin-bottom: 15px;
  line-height: 1.4;
}
.project-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.meta-item {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #757575;
}
.meta-item i {
  margin-right: 8px;
  width: 16px;
  text-align: center;
}
</style>
