<!-- src/views/TaskDetail.vue -->
<template>
  <div class="task-detail">
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <span>Loading task...</span>
    </div>

    <div v-else-if="!task" class="error-state">
      Task not found or you don't have permission to view it.
    </div>

    <div v-else>
      <div class="task-header">
        <div class="back-link">
          <router-link :to="`/projects/${task.projectId}`">
            <i class="fas fa-arrow-left"></i> Back to Project
          </router-link>
        </div>

        <div class="task-title">
          <h1>{{ task.title }}</h1>
          <div class="task-badges">
            <span :class="['status-badge', `status-${task.status.toLowerCase()}`]">
              {{ task.status }}
            </span>
            <span :class="['priority-badge', `priority-${task.priority.toLowerCase()}`]">
              {{ task.priority }}
            </span>
          </div>
        </div>

        <div class="task-actions">
          <button
              v-if="task.status !== 'COMPLETED'"
              class="btn-complete"
              @click="completeTask"
          >
            <i class="fas fa-check"></i> Complete
          </button>
          <button class="btn-edit" @click="showEditForm = true">
            <i class="fas fa-edit"></i> Edit
          </button>
          <button class="btn-delete" @click="confirmDelete">
            <i class="fas fa-trash"></i> Delete
          </button>
        </div>
      </div>

      <div class="task-info">
        <div class="info-card">
          <div class="info-item">
            <span class="label">Project:</span>
            <router-link :to="`/projects/${task.projectId}`">
              {{ task.project ? task.project.name : 'Unknown' }}
            </router-link>
          </div>

          <div class="info-item">
            <span class="label">Assignee:</span>
            <span>{{ task.assignee ? task.assignee.username : 'Unassigned' }}</span>
          </div>

          <div class="info-item">
            <span class="label">Created by:</span>
            <span>{{ task.creator ? task.creator.username : 'Unknown' }}</span>
          </div>
        </div>

        <div class="info-card">
          <div class="info-item">
            <span class="label">Start Date:</span>
            <span>{{ formatDate(task.startDate) }}</span>
          </div>

          <div class="info-item">
            <span class="label">Due Date:</span>
            <span :class="{ 'overdue': isOverdue(task.dueDate) }">
              {{ formatDate(task.dueDate) }}
            </span>
          </div>

          <div class="info-item">
            <span class="label">Created At:</span>
            <span>{{ formatDate(task.createTime) }}</span>
          </div>
        </div>
      </div>

      <div class="task-description">
        <h3>Description</h3>
        <p>{{ task.description || 'No description provided.' }}</p>
      </div>

      <div v-if="showEditForm" class="modal">
        <div class="modal-content">
          <div class="modal-header">
            <h3>Edit Task</h3>
            <button class="btn-close" @click="showEditForm = false">×</button>
          </div>
          <div class="modal-body">
            <TaskForm
                :task="task"
                :projectId="task.projectId"
                :users="teamMembers"
                :loading="formLoading"
                @submit="saveTask"
                @cancel="showEditForm = false"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';
import TaskForm from '@/components/TaskForm.vue';

export default {
  name: 'TaskDetail',
  components: {
    TaskForm
  },
  data() {
    return {
      loading: false,
      formLoading: false,
      showEditForm: false,
      teamMembers: []
    };
  },
  computed: {
    ...mapGetters('tasks', ['currentTask']),

    taskId() {
      return parseInt(this.$route.params.id);
    },

    task() {
      return this.currentTask;
    }
  },
  methods: {
    formatDate(dateString) {
      if (!dateString) return '';
      const date = new Date(dateString);
      return date.toLocaleDateString();
    },

    isOverdue(dateString) {
      if (!dateString) return false;
      const dueDate = new Date(dateString);
      const today = new Date();
      return dueDate < today && dueDate.toDateString() !== today.toDateString();
    },

    async fetchTask() {
      this.loading = true;
      try {
        await this.$store.dispatch('tasks/fetchTaskById', this.taskId);
      } catch (error) {
        console.error('Failed to fetch task:', error);
        this.$toast.error('Failed to load task details');
      } finally {
        this.loading = false;
      }
    },

    async fetchTeamMembers() {
      try {
        if (this.task && this.task.project && this.task.project.teamId) {
          await this.$store.dispatch('teams/fetchTeamMembers', this.task.project.teamId);
          this.teamMembers = this.$store.getters['teams/teamMembers'] || [];
        }
      } catch (error) {
        console.error('Failed to fetch team members:', error);
      }
    },

    async completeTask() {
      try {
        if (!this.task || !this.task.id) {
          throw new Error('Task information is missing');
        }

        const updatedTask = { ...this.task, status: 'COMPLETED' };

        await this.$store.dispatch('tasks/updateTask', {
          id: this.task.id,
          task: updatedTask
        });

        this.$toast.success('Task completed successfully');
        this.fetchTask(); // Refresh task data
      } catch (error) {
        console.error('Failed to complete task:', error);
        const errorMessage = 'Failed to complete task';
        this.$toast.error(errorMessage);
      }
    },

    async saveTask(taskData) {
      this.formLoading = true;
      try {
        if (!this.taskId) {
          throw new Error('Task ID is missing');
        }

        await this.$store.dispatch('tasks/updateTask', {
          id: this.taskId,
          task: taskData
        });

        this.showEditForm = false;
        this.$toast.success('Task updated successfully');
        this.fetchTask();
      } catch (error) {
        console.error('Failed to save task:', error);
        const errorMessage = error && error.message ? error.message : 'Unknown error';
        this.$toast.error(`Failed to save task: ${errorMessage}`);
      } finally {
        this.formLoading = false;
      }
    },

    confirmDelete() {
      if (confirm('Are you sure you want to delete this task? This action cannot be undone.')) {
        this.deleteTask();
      }
    },

    async deleteTask() {
      try {
        if (!this.task || !this.task.id || !this.task.projectId) {
          throw new Error('Task information is missing');
        }

        const projectId = this.task.projectId;
        await this.$store.dispatch('tasks/deleteTask', this.taskId);
        this.$toast.success('Task deleted successfully');
        this.$router.push(`/projects/${projectId}`);
      } catch (error) {
        console.error('Failed to delete task:', error);
        const errorMessage = error && error.message ? error.message : 'Unknown error';
        this.$toast.error(`Failed to delete task: ${errorMessage}`);
      }
    }
  },
  created() {
    this.fetchTask();
  },
  watch: {
    task: {
      handler(newTask) {
        if (newTask && newTask.project && newTask.project.teamId) {
          this.fetchTeamMembers();
        }
      },
      immediate: true
    }
  }
};
</script>

<style scoped>
.task-detail {
  padding: 20px;
}

.loading, .error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px;
  color: #757575;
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

.back-link {
  margin-bottom: 15px;
}

.back-link a {
  color: #333;
  text-decoration: none;
  display: flex;
  align-items: center;
}

.back-link i {
  margin-right: 5px;
}

.task-header {
  margin-bottom: 20px;
}

.task-title {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.task-title h1 {
  margin: 0;
  margin-right: 15px;
}

.task-badges {
  display: flex;
  gap: 10px;
}

.status-badge, .priority-badge {
  font-size: 14px;
  padding: 5px 10px;
  border-radius: 15px;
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

.task-actions {
  display: flex;
  gap: 10px;
}

.btn-complete, .btn-edit, .btn-delete {
  padding: 8px 15px;
  border-radius: 4px;
  border: none;
  display: flex;
  align-items: center;
  cursor: pointer;
}

.btn-complete {
  background-color: #4caf50;
  color: white;
}

.btn-edit {
  background-color: #f5f5f5;
  color: #333;
}

.btn-delete {
  background-color: #ffebee;
  color: #c62828;
}

.btn-complete i, .btn-edit i, .btn-delete i {
  margin-right: 5px;
}

.task-info {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

.info-card {
  background-color: white;
  padding: 15px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.info-item {
  margin-bottom: 10px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-item .label {
  font-size: 14px;
  color: #757575;
  margin-right: 5px;
}

.overdue {
  color: #c62828;
  font-weight: 500;
}

.task-description {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.task-description h3 {
  margin-top: 0;
  margin-bottom: 10px;
}

.modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 100;
}

.modal-content {
  background-color: white;
  border-radius: 8px;
  width: 600px;
  max-width: 90%;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
}

.modal-header h3 {
  margin: 0;
}

.btn-close {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
}

.modal-body {
  padding: 20px;
}
</style>
