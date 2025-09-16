<!-- src/components/TaskList.vue -->
<template>
  <div class="task-list">
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <span>Loading tasks...</span>
    </div>

    <div v-else-if="tasks.length === 0" class="empty-state">
      No tasks found.
    </div>

    <div v-else class="task-items">
      <div
          v-for="task in tasks"
          :key="task.id"
          class="task-item"
          :class="{ 'completed': task.status === 'COMPLETED' }"
      >
        <div class="task-header">
          <div class="task-title">
            <span
                class="priority-indicator"
                :class="'priority-' + task.priority.toLowerCase()"
            ></span>
            <router-link :to="`/tasks/${task.id}`">{{ task.title }}</router-link>
          </div>
          <div class="task-status">
            <span :class="'status-' + task.status.toLowerCase()">
              {{ task.status }}
            </span>
          </div>
        </div>

        <div class="task-info">
          <div class="task-dates">
            <span class="due-date" :class="{ 'overdue': isOverdue(task.dueDate) }">
              <i class="fas fa-calendar-alt"></i>
              Due: {{ formatDate(task.dueDate) }}
            </span>
          </div>

          <div class="task-assignee" v-if="task.assignee">
            <span>
              <i class="fas fa-user"></i>
              {{ task.assignee.username }}
            </span>
          </div>
        </div>

        <div class="task-actions">
          <button
              v-if="task.status !== 'COMPLETED'"
              class="btn-complete"
              @click="completeTask(task.id)"
          >
            Complete
          </button>
          <button
              class="btn-edit"
              @click="$emit('edit', task)"
          >
            Edit
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'TaskList',
  props: {
    tasks: {
      type: Array,
      required: true
    },
    loading: {
      type: Boolean,
      default: false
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
    completeTask(taskId) {
      this.$emit('complete', taskId);
    }
  }
};
</script>

<style scoped>
.task-list {
  margin-bottom: 20px;
}

.task-items {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.task-item {
  background-color: white;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s;
}

.task-item:hover {
  transform: translateY(-2px);
}

.task-item.completed {
  opacity: 0.7;
  background-color: #f5f5f5;
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.task-title {
  display: flex;
  align-items: center;
  font-weight: 500;
}

.priority-indicator {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  margin-right: 8px;
}

.priority-high {
  background-color: #f44336;
}

.priority-medium {
  background-color: #ff9800;
}

.priority-low {
  background-color: #4caf50;
}

.task-status {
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

.task-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  font-size: 14px;
  color: #666;
}

.task-dates i, .task-assignee i {
  margin-right: 5px;
}

.due-date.overdue {
  color: #f44336;
  font-weight: 500;
}

.task-actions {
  display: flex;
  gap: 10px;
}

.task-actions button {
  padding: 6px 12px;
  border-radius: 4px;
  border: none;
  cursor: pointer;
  font-size: 14px;
}

.btn-complete {
  background-color: #4caf50;
  color: white;
}

.btn-edit {
  background-color: #f5f5f5;
  color: #333;
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px;
  color: #757575;
}

.spinner {
  border: 3px solid #f3f3f3;
  border-top: 3px solid #4caf50;
  border-radius: 50%;
  width: 24px;
  height: 24px;
  animation: spin 1s linear infinite;
  margin-bottom: 10px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.empty-state {
  text-align: center;
  padding: 30px;
  color: #757575;
}
</style>
