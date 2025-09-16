<template>
  <div class="dashboard">
    <h1>主页</h1>

    <div class="dashboard-stats">
      <div class="stat-card">
        <h3>我的项目</h3>
        <div class="stat-value">{{ myProjects.length }}</div>
      </div>

      <div class="stat-card">
        <h3>我的任务</h3>
        <div class="stat-value">{{ myTasks.length }}</div>
      </div>

      <div class="stat-card">
        <h3>待办事项</h3>
        <div class="stat-value">{{ pendingTasks.length }}</div>
      </div>
    </div>

    <div class="dashboard-sections">
      <div class="section">
        <div class="section-header">
          <h2>最近项目</h2>
          <router-link to="/projects" class="view-all">全部项目</router-link>
        </div>

        <div class="project-cards">
          <ProjectCard
              v-for="project in recentProjects"
              :key="project.id"
              :project="project"
          />

          <div v-if="recentProjects.length === 0" class="empty-state">
            No projects found.
          </div>
        </div>
      </div>

      <div class="section">
        <div class="section-header">
          <h2>我的任务</h2>
          <router-link to="/tasks" class="view-all">全部任务</router-link>
        </div>

        <TaskList
            :tasks="recentTasks"
            :loading="tasksLoading"
        />

        <div v-if="recentTasks.length === 0 && !tasksLoading" class="empty-state">
          No tasks assigned to you.
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';
import ProjectCard from '@/components/ProjectCard.vue';
import TaskList from '@/components/TaskList.vue';

export default {
  name: 'Dashboard',
  components: {
    ProjectCard,
    TaskList
  },
  data() {
    return {
      tasksLoading: false
    };
  },
  computed: {
    ...mapGetters('auth', ['currentUser']),
    ...mapGetters('projects', ['allProjects']),
    ...mapGetters('tasks', ['allTasks']),

    myProjects() {
      if (!this.allProjects || !Array.isArray(this.allProjects)) {
        return [];
      }
      return this.allProjects.filter(project =>
          project.creatorId === this.currentUser?.id
      );
    },

    recentProjects() {
      return this.myProjects.slice(0, 3);
    },

    myTasks() {
      if (!this.allTasks || !Array.isArray(this.allTasks)) {
        return [];
      }
      return this.allTasks.filter(task =>
          task.assigneeId === this.currentUser?.id
      );
    },

    pendingTasks() {
      return this.myTasks.filter(task =>
          task.status !== 'COMPLETED'
      );
    },

    recentTasks() {
      return this.myTasks.slice(0, 5);
    }
  },
  async created() {
    this.tasksLoading = true;
    try {
      await this.$store.dispatch('projects/fetchProjects');
      await this.$store.dispatch('tasks/fetchTasksByAssignee', this.currentUser?.id);
    } finally {
      this.tasksLoading = false;
    }
  }
};
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.dashboard-stats {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  margin-top: 10px;
}

.dashboard-sections {
  display: grid;
  grid-template-columns: 1fr;
  gap: 30px;
}

@media (min-width: 1024px) {
  .dashboard-sections {
    grid-template-columns: 1fr 1fr;
  }
}

.section {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.view-all {
  color: #4caf50;
  text-decoration: none;
}

.project-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 15px;
}

.empty-state {
  padding: 20px;
  text-align: center;
  color: #757575;
}
</style>
