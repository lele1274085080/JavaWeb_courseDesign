<!-- src/components/TaskForm.vue -->
<template>
  <div class="task-form">
    <h3>{{ isEdit ? 'Edit Task' : 'Create New Task' }}</h3>

    <form @submit.prevent="handleSubmit">
      <div class="form-group">
        <label for="title">Title</label>
        <input
            type="text"
            id="title"
            v-model="taskData.title"
            required
        />
      </div>

      <div class="form-group">
        <label for="description">Description</label>
        <textarea
            id="description"
            v-model="taskData.description"
            rows="4"
        ></textarea>
      </div>

      <div class="form-row">
        <div class="form-group">
          <label for="status">Status</label>
          <select id="status" v-model="taskData.status">
            <option value="PENDING">Pending</option>
            <option value="INPROGRESS">In Progress</option>
            <option value="COMPLETED">Completed</option>
          </select>
        </div>

        <div class="form-group">
          <label for="priority">Priority</label>
          <select id="priority" v-model="taskData.priority">
            <option value="LOW">Low</option>
            <option value="MEDIUM">Medium</option>
            <option value="HIGH">High</option>
          </select>
        </div>
      </div>

      <div class="form-row">
        <div class="form-group">
          <label for="startDate">Start Date</label>
          <input
              type="date"
              id="startDate"
              v-model="taskData.startDate"
              required
          />
        </div>

        <div class="form-group">
          <label for="dueDate">Due Date</label>
          <input
              type="date"
              id="dueDate"
              v-model="taskData.dueDate"
              required
          />
        </div>
      </div>

      <div class="form-group" v-if="users.length > 0">
        <label for="assignee">Assignee</label>
        <select id="assignee" v-model="taskData.assigneeId">
          <option value="">Unassigned</option>
          <option
              v-for="user in users"
              :key="user.id"
              :value="user.id"
          >
            {{ user.username }}
          </option>
        </select>
      </div>

      <div class="form-actions">
        <button type="button" class="btn-cancel" @click="$emit('cancel')">
          Cancel
        </button>
        <button type="submit" class="btn-save" :disabled="loading">
          {{ loading ? 'Saving...' : 'Save Task' }}
        </button>
      </div>
    </form>
  </div>
</template>

<script>
export default {
  name: 'TaskForm',
  props: {
    task: {
      type: Object,
      default: () => ({})
    },
    projectId: {
      type: Number,
      default: null
    },
    users: {
      type: Array,
      default: () => []
    },
    loading: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      taskData: {
        title: '',
        description: '',
        status: 'PENDING',
        priority: 'MEDIUM',
        startDate: this.formatDateForInput(new Date()),
        dueDate: '',
        projectId: this.projectId,
        assigneeId: ''
      }
    };
  },
  computed: {
    isEdit() {
      return this.task && Object.keys(this.task).length > 0;
    }
  },
  methods: {
    formatDateForInput(date) {
      if (!date) return '';
      const d = new Date(date);
      let month = '' + (d.getMonth() + 1);
      let day = '' + d.getDate();
      const year = d.getFullYear();

      if (month.length < 2) month = '0' + month;
      if (day.length < 2) day = '0' + day;

      return [year, month, day].join('-');
    },
    handleSubmit() {
      const taskToSubmit = { ...this.taskData };

      // 如果是编辑模式，确保保留原始任务ID
      if (this.isEdit && this.task.id) {
        taskToSubmit.id = this.task.id;
      }
      this.$emit('submit', this.taskData);
    }
  },
  watch: {
    task: {
      handler(newTask) {
        if (newTask && Object.keys(newTask).length > 0) {
          this.taskData = {
            ...newTask,
            startDate: this.formatDateForInput(newTask.startDate),
            dueDate: this.formatDateForInput(newTask.dueDate)
          };
        }
      },
      immediate: true
    },
    projectId: {
      handler(newProjectId) {
        if (newProjectId) {
          this.taskData.projectId = newProjectId;
        }
      },
      immediate: true
    }
  }
};
</script>

<style scoped>
.task-form {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

h3 {
  margin-top: 0;
  margin-bottom: 20px;
}

.form-group {
  margin-bottom: 15px;
}

.form-row {
  display: flex;
  gap: 15px;
}

.form-row .form-group {
  flex: 1;
}

label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
}

input, textarea, select {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
}

textarea {
  resize: vertical;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

button {
  padding: 10px 20px;
  border-radius: 4px;
  border: none;
  font-size: 16px;
  cursor: pointer;
}

.btn-save {
  background-color: #4caf50;
  color: white;
}

.btn-save:disabled {
  background-color: #a5d6a7;
  cursor: not-allowed;
}

.btn-cancel {
  background-color: #f5f5f5;
  color: #333;
}
</style>
