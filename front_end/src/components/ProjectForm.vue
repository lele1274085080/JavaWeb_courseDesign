<!--components/ProjectForm.vue-->
<template>
  <div class="project-form">
    <h3>{{ isEdit ? 'Edit Project' : 'Create New Project' }}</h3>

    <form @submit.prevent="handleSubmit">
      <div class="form-group">
        <label for="name">Project Name</label>
        <input
            type="text"
            id="name"
            v-model="projectData.name"
            required
        />
      </div>

      <div class="form-group">
        <label for="description">Description</label>
        <textarea
            id="description"
            v-model="projectData.description"
            rows="4"
        ></textarea>
      </div>

      <div class="form-row">
        <div class="form-group">
          <label for="status">Status</label>
          <select id="status" v-model="projectData.status">
            <option value="PENDING">Pending</option>
            <option value="INPROGRESS">In Progress</option>
            <option value="COMPLETED">Completed</option>
          </select>
        </div>

        <div class="form-group">
          <label for="priority">Priority</label>
          <select id="priority" v-model="projectData.priority">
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
              v-model="projectData.startDate"
              required
          />
        </div>

        <div class="form-group">
          <label for="endDate">End Date</label>
          <input
              type="date"
              id="endDate"
              v-model="projectData.endDate"
              required
          />
        </div>
      </div>

      <div class="form-group" v-if="teams.length > 0">
        <label for="teamId">Team</label>
        <select id="teamId" v-model="projectData.teamId">
          <option value="">No Team</option>
          <option
              v-for="team in teams"
              :key="team.id"
              :value="team.id"
          >
            {{ team.name }}
          </option>
        </select>
      </div>

      <div class="form-group" v-if="showBudgetFields">
        <label for="budget">Budget</label>
        <div class="budget-input">
          <span class="currency-symbol">$</span>
          <input
              type="number"
              id="budget"
              v-model="projectData.budget"
              min="0"
              step="0.01"
          />
        </div>
      </div>

      <div class="form-group">
        <label class="checkbox-label">
          <input
              type="checkbox"
              v-model="projectData.isPublic"
          />
          Make this project public
        </label>
      </div>

      <div class="form-actions">
        <button type="button" class="btn-cancel" @click="$emit('cancel')">
          Cancel
        </button>
        <button type="submit" class="btn-save" :disabled="loading">
          {{ loading ? 'Saving...' : 'Save Project' }}
        </button>
      </div>
    </form>
  </div>
</template>

<script>
export default {
  name: 'ProjectForm',
  props: {
    project: {
      type: Object,
      default: () => ({})
    },
    teams: {
      type: Array,
      default: () => []
    },
    loading: {
      type: Boolean,
      default: false
    },
    showBudgetFields: {
      type: Boolean,
      default: true
    }
  },
  data() {
    // 设置默认结束日期为30天后
    const today = new Date();
    const endDate = new Date();
    endDate.setDate(today.getDate() + 30);

    return {
      projectData: {
        name: '',
        description: '',
        status: 'PENDING',
        priority: 'MEDIUM',
        startDate: this.formatDateForInput(today),
        endDate: this.formatDateForInput(endDate),
        teamId: '',
        budget: 0,
        isPublic: false,
        creatorId: parseInt(localStorage.getItem('userId')) || 1
      }
    };
  },
  computed: {
    isEdit() {
      return Object.keys(this.project).length > 0;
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
      // 验证表单数据
      if (!this.projectData.name) {
        alert('Project name is required');
        return;
      }

      if (!this.projectData.startDate) {
        alert('Start date is required');
        return;
      }

      console.log('Form data being submitted:', this.projectData);
      this.$emit('submit', {...this.projectData});
    }
    },
  watch: {
    project: {
      handler(newProject) {
        if (newProject && Object.keys(newProject).length > 0) {
          this.projectData = {
            ...newProject,
            startDate: this.formatDateForInput(newProject.startDate),
            endDate: this.formatDateForInput(newProject.endDate)
          };
        }
      },
      immediate: true
    }
  }
};
</script>

<style scoped>
.project-form {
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

.checkbox-label {
  display: flex;
  align-items: center;
  font-weight: normal;
}

.checkbox-label input {
  margin-right: 10px;
}

input, textarea, select {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
}

input[type="checkbox"] {
  width: auto;
}

textarea {
  resize: vertical;
}

.budget-input {
  position: relative;
}

.currency-symbol {
  position: absolute;
  left: 10px;
  top: 10px;
}

.budget-input input {
  padding-left: 25px;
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
