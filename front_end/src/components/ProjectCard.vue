<!--views/ProjectCard.vue-->
<template>
  <div class="project-card" :class="{ 'completed': isValidProject && project.status === 'COMPLETED' }">
    <div v-if="isValidProject">
      <div class="card-header">
        <div class="status-badge" :class="project.status ? `status-${project.status.toLowerCase()}` : ''">
          {{ project.status || 'Unknown' }}
        </div>
        <div class="priority-badge" :class="project.priority ? `priority-${project.priority.toLowerCase()}` : ''">
          {{ project.priority || 'Unknown' }}
        </div>
      </div>

      <div class="card-body">
        <h3 class="project-title">
          <router-link :to="`/projects/${project.id}`">
            {{ project.name || 'Unnamed Project' }}
          </router-link>
        </h3>

        <p class="project-description">
          {{ truncateDescription(project.description) }}
        </p>

        <div class="project-meta">
          <div class="meta-item">
            <i class="fas fa-calendar-alt"></i>
            <span>{{ formatDate(project.startDate) }} - {{ formatDate(project.endDate) }}</span>
          </div>

          <div class="meta-item" v-if="project.team">
            <i class="fas fa-users"></i>
            <span>{{ project.team.name }}</span>
          </div>

          <div class="meta-item">
            <i class="fas fa-tasks"></i>
            <span>{{ taskCount }} tasks</span>
          </div>
        </div>
      </div>

      <div class="card-footer">
        <router-link :to="`/projects/${project.id}`" class="btn-view">
          View Project
        </router-link>
      </div>
    </div>
    <div v-else class="error-message">
      Invalid project data
    </div>
  </div>
</template>

<script>
export default {
  name: 'ProjectCard',
  props: {
    project: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      localTaskCount: 0,
      isLoading: false
    };
  },
  computed: {
    isValidProject() {
      return this.project && typeof this.project === 'object';
    },
    taskCount() {
      // 首先检查本地计数
      if (this.localTaskCount > 0) {
        return this.localTaskCount;
      }

      // 然后检查项目中的任务数组
      if (this.isValidProject && this.project.tasks && Array.isArray(this.project.tasks)) {
        return this.project.tasks.length;
      }

      // 如果都没有，返回0
      return 0;
    }
  },
  methods: {
    formatDate(dateString) {
      if (!dateString) return '';
      const date = new Date(dateString);
      return date.toLocaleDateString();
    },

    truncateDescription(text) {
      if (!text) return '';
      return text.length > 100 ? text.substring(0, 97) + '...' : text;
    },

    navigateToProject() {
      if (this.project && this.project.id) {
        this.$router.push(`/projects/${this.project.id}`);
      } else {
        console.error('Invalid project ID');
      }
    },

    async fetchTaskCount() {
      if (!this.project || !this.project.id || this.isLoading) return;

      this.isLoading = true;
      try {
        // 使用Vuex store action代替直接fetch
        const response = await this.$store.dispatch('tasks/fetchTasksByProject', this.project.id);
        if (Array.isArray(response)) {
          this.localTaskCount = response.length;
        } else {
          console.warn(`Unexpected response format for project ${this.project.id} tasks:`, response);
          this.localTaskCount = 0;
        }
      } catch (error) {
        console.error(`Error fetching task count for project ${this.project.id}:`, error);
        this.localTaskCount = 0;
      } finally {
        this.isLoading = false;
      }
    }
  },
  created() {
    // 调试日志
    console.log(`Project data for ID ${this.project.id}:`, this.project);

    // 如果项目中没有tasks数组，尝试获取任务计数
    if (this.isValidProject && (!this.project.tasks || !Array.isArray(this.project.tasks))) {
      console.log(`Fetching tasks for project ${this.project.id} because tasks array is missing or invalid`);
      this.fetchTaskCount();
    }
  }
};
</script>

<style scoped>
.project-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s, box-shadow 0.2s;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.project-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.project-card.completed {
  border-left: 4px solid #4caf50;
}

.card-header {
  display: flex;
  justify-content: space-between;
  padding: 15px;
  background-color: #f9f9f9;
  border-bottom: 1px solid #eee;
}

.status-badge, .priority-badge {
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
  flex-grow: 1;
}

.project-title {
  margin-top: 0;
  margin-bottom: 10px;
}

.project-title a {
  color: #333;
  text-decoration: none;
}

.project-title a:hover {
  color: #4caf50;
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

.card-footer {
  padding: 15px;
  border-top: 1px solid #eee;
}

.btn-view {
  display: block;
  text-align: center;
  padding: 8px 0;
  background-color: #f5f5f5;
  color: #333;
  text-decoration: none;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.btn-view:hover {
  background-color: #e0e0e0;
}

.error-message {
  padding: 15px;
  color: #d32f2f;
  text-align: center;
}
</style>
