<template>
  <div class="tasks-container">
    <h1>我的任务</h1>

    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <span>Loading tasks...</span>
    </div>

    <div v-else-if="error" class="error-message">
      <p>{{ error }}</p>
      <button @click="loadTasks">Try Again</button>
    </div>

    <div v-else-if="tasks.length === 0" class="no-tasks">
      <p>You don't have any tasks assigned to you.</p>
    </div>

    <div v-else class="tasks-list">
      <div v-for="task in tasks" :key="task.id" class="task-card">
        <div class="task-header">
          <h3>{{ task.title }}</h3>
          <div class="task-badges">
            <span :class="['status-badge', `status-${task.status.toLowerCase()}`]">
              {{ task.status }}
            </span>
            <span :class="['priority-badge', `priority-${task.priority.toLowerCase()}`]">
              {{ task.priority }}
            </span>
          </div>
        </div>

        <p class="task-description">{{ task.description || 'No description provided.' }}</p>

        <div class="task-details">
          <div class="info-item">
            <span class="label">Project:</span>
            <router-link :to="`/projects/${task.projectId}`">
              {{ task.project ? task.project.name : 'Unknown' }}
            </router-link>
          </div>

          <div class="info-item">
            <span class="label">Due Date:</span>
            <span :class="{ 'overdue': isOverdue(task.dueDate) }">
              {{ formatDate(task.dueDate) }}
            </span>
          </div>
        </div>

        <div class="task-actions">
          <button @click="viewTask(task.id)" class="btn-view">
            <i class="fas fa-eye"></i> View Details
          </button>
          <button
              v-if="task.status !== 'COMPLETED'"
              @click="completeTask(task.id)"
              class="btn-complete"
          >
            <i class="fas fa-check"></i> Complete
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState, mapGetters, mapActions } from 'vuex';

export default {
  name: 'Tasks',
  data() {
    return {
      userId: null
    };
  },
  computed: {
    ...mapState('tasks', ['tasks', 'loading', 'error', 'totalTasks']),
    ...mapGetters('tasks', ['isLoading'])
  },
  created() {
    this.loadTasks();
  },
  methods: {
    ...mapActions('tasks', ['fetchTasksByAssignee', 'updateTask']),

    async loadTasks() {
      try {
        // Get current user ID from auth store or localStorage
        this.userId = this.$store.state.auth?.user?.id ||
            JSON.parse(localStorage.getItem('user'))?.id;

        if (!this.userId) {
          this.$router.push('/login');
          return;
        }

        await this.fetchTasksByAssignee(this.userId);
      } catch (error) {
        console.error('Error loading tasks:', error);
      }
    },

    formatDate(dateString) {
      if (!dateString) return 'No due date';

      const date = new Date(dateString);
      return date.toLocaleDateString();
    },

    isOverdue(dateString) {
      if (!dateString) return false;
      const dueDate = new Date(dateString);
      const today = new Date();
      return dueDate < today && dueDate.toDateString() !== today.toDateString();
    },

    viewTask(taskId) {
      this.$router.push(`/tasks/${taskId}`);
    },

    async completeTask(taskId) {
      try {
        await this.updateTask({
          id: taskId,
          task: { status: 'COMPLETED' }
        });

        // Reload tasks to reflect changes
        this.loadTasks();
      } catch (error) {
        console.error('Error completing task:', error);
      }
    }
  }
};
</script>

<style scoped>
.tasks-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

h1 {
  margin-bottom: 20px;
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px;
}

.spinner {
  border: 3px solid #f3f3f3;
  border-top: 3px solid #4caf50;
  border-radius: 50%;
  width: 30px;
  height: 30px;
  animation: spin 1s linear infinite;
  margin-bottom: 15px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.error-message {
  background-color: #ffebee;
  color: #c62828;
  padding: 15px;
  border-radius: 4px;
  margin: 20px 0;
}

.no-tasks {
  text-align: center;
  padding: 40px;
  color: #757575;
}

.tasks-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.task-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 20px;
  transition: transform 0.2s, box-shadow 0.2s;
}

.task-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.task-header {
  margin-bottom: 15px;
}

.task-header h3 {
  margin: 0 0 10px 0;
}

.task-badges {
  display: flex;
  gap: 10px;
}

.status-badge, .priority-badge {
  font-size: 12px;
  padding: 3px 8px;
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

.task-description {
  margin: 15px 0;
  color: #555;
  font-size: 14px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.task-details {
  margin-bottom: 15px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
}

.info-item .label {
  font-size: 14px;
  color: #757575;
}

.overdue {
  color: #c62828;
  font-weight: 500;
}

.task-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 15px;
}

.btn-view, .btn-complete {
  padding: 8px 12px;
  border-radius: 4px;
  border: none;
  display: flex;
  align-items: center;
  cursor: pointer;
  font-size: 14px;
}

.btn-view {
  background-color: #f5f5f5;
  color: #333;
}

.btn-view:hover {
  background-color: #e0e0e0;
}

.btn-complete {
  background-color: #4caf50;
  color: white;
}

.btn-complete:hover {
  background-color: #388e3c;
}

.btn-view i, .btn-complete i {
  margin-right: 5px;
}
</style>
