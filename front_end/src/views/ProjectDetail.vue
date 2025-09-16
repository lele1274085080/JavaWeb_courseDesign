<template>
  <div class="project-detail">
    <h2>项目详情</h2>
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="project" class="project-card">
      <!-- 卡片头部：状态和优先级 -->
      <div class="card-header">
        <div class="status-badge" :class="project.status ? `status-${project.status.toLowerCase()}` : ''">
          {{ project.status || '未知状态' }}
        </div>
        <div class="priority-badge" :class="project.priority ? `priority-${project.priority.toLowerCase()}` : ''">
          {{ project.priority || '未知优先级' }}
        </div>
      </div>

      <!-- 卡片主体：显示/编辑模式 -->
      <div class="card-body">
        <!-- 显示模式 -->
        <div v-if="!isEditing">
          <h3 class="project-title">{{ project.name || '未命名项目' }}</h3>
          <p class="project-description">{{ project.description || '无描述' }}</p>
          <div class="project-meta">
            <div class="meta-item">
              <i class="fas fa-calendar-alt"></i>
              <span>{{ formatDate(project.startDate) }} - {{ formatDate(project.endDate) }}</span>
            </div>
            <!-- 修改团队信息显示 -->
            <div class="meta-item">
              <i class="fas fa-users"></i>
              <span v-if="teamLoading">加载团队信息...</span>
              <span v-else-if="teamName">{{ teamName }}</span>
              <span v-else>无团队信息</span>
            </div>
            <!-- 防御性检查 projectTasks -->
            <div class="meta-item" v-if="!tasksLoading && projectTasks && Array.isArray(projectTasks)">
              <i class="fas fa-tasks"></i>
              <span>{{ projectTasks.length }} 个任务</span>
            </div>
            <div class="meta-item" v-else>
              <i class="fas fa-tasks"></i>
              <span>0 个任务</span>
            </div>
          </div>
          <button v-if="canEdit" @click="startEditing" class="btn-edit">编辑项目</button>
        </div>

        <!-- 编辑模式 -->
        <form v-else @submit.prevent="saveProject">
          <div class="form-group">
            <label>项目名称:</label>
            <input v-model="editedProject.name" required :class="{ 'error': !editedProject.name }" />
            <span v-if="!editedProject.name" class="error-text">项目名称不能为空</span>
          </div>
          <div class="form-group">
            <label>项目描述:</label>
            <textarea v-model="editedProject.description"></textarea>
          </div>
          <div class="form-group">
            <label>状态:</label>
            <select v-model="editedProject.status">
              <option value="PENDING">待开始</option>
              <option value="INPROGRESS">进行中</option>
              <option value="COMPLETED">已完成</option>
            </select>
          </div>
          <div class="form-group">
            <label>优先级:</label>
            <select v-model="editedProject.priority">
              <option value="HIGH">高</option>
              <option value="MEDIUM">中</option>
              <option value="LOW">低</option>
            </select>
          </div>
          <div class="form-group">
            <label>开始日期:</label>
            <input type="date" v-model="editedProject.startDate" />
          </div>
          <div class="form-group">
            <label>结束日期:</label>
            <input type="date" v-model="editedProject.endDate" />
          </div>
          <div class="form-actions">
            <button type="submit" :disabled="!editedProject.name || saving">保存修改</button>
            <button type="button" @click="cancelEditing" :disabled="saving">取消</button>
          </div>
        </form>

        <!-- 任务列表 -->
        <div class="project-tasks" v-if="projectTasks && Array.isArray(projectTasks) && projectTasks.length">
          <h4>任务列表</h4>
          <TaskList :tasks="projectTasks" @edit-task="editTask" @complete-task="completeTask" />
        </div>
        <button v-if="canEdit" @click="showTaskForm = true" class="btn-add-task">添加任务</button>

        <!-- 任务表单 -->
        <TaskForm
            v-if="showTaskForm"
            :task="editingTask || {}"
            :project-id="projectId"
            :users="teamMembers"
            @submit="saveTask"
            @cancel="closeTaskForm"
            :loading="taskFormLoading"
        />

        <!-- 文件管理 -->
        <div class="project-files" v-if="!filesLoading && projectFiles && Array.isArray(projectFiles) && projectFiles.length">
          <h4>项目文件</h4>
          <ul>
            <li v-for="file in projectFiles" :key="file.id">
              <a href="#" @click.prevent="downloadFile(file.id)">{{ file.originalName }}</a>
              <span> ({{ formatFileSize(file.fileSize) }}, 上传于 {{ formatDate(file.uploadTime) }})</span>
              <button v-if="canEdit" @click="deleteFile(file.id)" class="btn-delete-file">删除</button>
            </li>
          </ul>
        </div>

        <button v-if="canEdit" @click="showFileUpload = true" class="btn-upload-file">上传文件</button>
        <FileUpload
            v-if="showFileUpload"
            :project-id="projectId"
            @upload="handleFileUpload"
            @cancel="showFileUpload = false"
            :loading="fileUploadLoading"
        />
      </div>

      <!-- 卡片底部 -->
      <div class="card-footer">
        <router-link to="/projects" class="btn-back">返回项目列表</router-link>
        <button v-if="canEdit" @click="confirmDelete" class="btn-delete">删除项目</button>
      </div>
    </div>
    <div v-else class="error-message">无法加载项目数据</div>
  </div>
</template>

<script>
import {mapGetters, mapState} from 'vuex';
import TaskList from '@/components/TaskList.vue';
import TaskForm from '@/components/TaskForm.vue';
import FileUpload from '@/components/FileUpload.vue';

export default {
  name: 'ProjectDetail',
  components: {
    TaskList,
    TaskForm,
    FileUpload,
  },
  data() {
    return {
      loading: false, // 修改：从computed移到data
      tasksLoading: false,
      filesLoading: false,
      taskFormLoading: false,
      fileUploadLoading: false,
      showTaskForm: false,
      showFileUpload: false,
      editingTask: {},
      teamMembers: [], // 保留这个字段以供任务表单使用
      teamLoading: false, // 添加团队加载状态
      teamName: '', // 添加团队名称字段
      isEditing: false,
      editedProject: null,
      saving: false,
    };
  },
  computed: {
    ...mapGetters('auth', ['currentUser', 'isAuthenticated']),
    ...mapGetters('projects', ['currentProject']),
    ...mapState('tasks', ['tasks', 'error', 'totalTasks']), // 修改：移除loading
    ...mapGetters('tasks', ['allTasks']),
    ...mapGetters('files', ['allFiles']),
    projectId() {
      return parseInt(this.$route.params.id);
    },
    project() {
      return this.currentProject;
    },
    projectTasks() {
      return Array.isArray(this.allTasks) ? this.allTasks : [];
    },
    projectFiles() {
      return Array.isArray(this.allFiles) ? this.allFiles : [];
    },
    canEdit() {
      return (
          this.isAuthenticated &&
          this.project &&
          (this.currentUser.role === 'ADMIN' || this.currentUser.id === this.project.creatorId)
      );
    },
  },
  watch: {
    project: {
      handler() {
        if (this.project) {
          this.editedProject = { ...this.project };
          // 如果项目中有teamName，更新团队名称
          if (this.project.teamName) {
            this.teamName = this.project.teamName;
          }
        }
      },
      immediate: true,
    },
  },
  methods: {
    formatDate(dateString) {
      if (!dateString) return '未设置';
      const date = new Date(dateString);
      return date.toLocaleDateString('zh-CN');
    },
    formatFileSize(size) {
      if (!size) return '未知大小';
      if (size < 1024) return size + ' B';
      else if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB';
      else if (size < 1024 * 1024 * 1024) return (size / (1024 * 1024)).toFixed(2) + ' MB';
      else return (size / (1024 * 1024 * 1024)).toFixed(2) + ' GB';
    },
    async fetchProject() {
      this.loading = true;
      try {
        await this.$store.dispatch('projects/fetchProject', this.projectId);
      } catch (error) {
        this.$toast.error(`加载项目失败：${error.message || '未知错误'}`);
      } finally {
        this.loading = false;
      }
    },
    async fetchTasks() {
      this.tasksLoading = true;
      try {
        await this.$store.dispatch('tasks/fetchTasksByProject', this.projectId);
        if (!Array.isArray(this.allTasks)) {
          this.$store.commit('tasks/setTasks', []);
        }
      } catch (error) {
        this.$toast.error(`加载任务失败：${error.message || '未知错误'}`);
        this.$store.commit('tasks/setTasks', []);
      } finally {
        this.tasksLoading = false;
      }
    },
    async fetchFiles() {
      this.filesLoading = true;
      try {
        await this.$store.dispatch('files/fetchProjectFiles', this.projectId);
        console.log('Files:', this.projectFiles);
      } catch (error) {
        this.$toast.error(`加载文件失败：${error.message || '未知错误'}`);
      } finally {
        this.filesLoading = false;
      }
    },
    async fetchTeamName() {
      this.teamLoading = true;
      try {
        console.log('开始获取项目团队，项目ID:', this.projectId);

        if (this.project) {
          try {
            const response = await this.$store.dispatch('teams/fetchTeamByProject', this.projectId);
            console.log('获取到的团队数据:', response);

            if (response && response.name) {
              this.teamName = response.name;
              console.log('设置团队名称为:', response.name);
            } else {
              console.log('API返回了响应，但没有找到有效的团队数据');
              this.teamName = '此项目未关联团队';
            }
          } catch (error) {
            console.error('API调用失败:', error);
            // 更好地处理401错误
            if (error.message && error.message.includes('401')) {
              this.teamName = '需要登录查看团队信息';
            } else {
              this.teamName = '获取团队信息失败';
            }
          }
        } else {
          console.log('项目数据不可用');
          this.teamName = '无法获取项目信息';
        }
      } catch (error) {
        console.error('获取团队名称过程中出现错误:', error);
        this.teamName = '获取团队信息失败';
      } finally {
        this.teamLoading = false;
      }
    },
    async fetchTeamMembers() {
      // 为了保持与TaskForm兼容，获取一些默认用户
      this.teamMembers = [];
    },
    startEditing() {
      this.isEditing = true;
      this.editedProject = { ...this.project };
    },
    async saveProject() {
      if (!this.editedProject.name) {
        this.$toast.error('项目名称不能为空');
        return;
      }
      this.saving = true;
      try {
        await this.$store.dispatch('projects/updateProject', {
          id: this.projectId,
          project: this.editedProject,
        });
        this.$toast.success('项目更新成功');
        this.isEditing = false;
      } catch (error) {
        this.$toast.error(`更新项目失败：${error.message || '未知错误'}`);
      } finally {
        this.saving = false;
      }
    },
    cancelEditing() {
      this.isEditing = false;
      this.editedProject = { ...this.project };
    },
    editTask(task) {
      this.editingTask = task;
      this.showTaskForm = true;
    },
    closeTaskForm() {
      this.showTaskForm = false;
      this.editingTask = null;
    },
    async saveTask(taskData) {
      this.taskFormLoading = true;
      console.log('Task data to save:', taskData);

      try {
        if (taskData.id) {
          console.log('Updating task with ID:', taskData.id);
          await this.$store.dispatch('tasks/updateTask', {
            id: taskData.id,
            task: taskData
          });
        } else {
          console.log('Creating new task');
          await this.$store.dispatch('tasks/createTask', taskData);
        }
        this.$toast.success('任务保存成功');
        this.closeTaskForm();
        this.fetchTasks();
      } catch (error) {
        console.error('Save task error:', error);
        this.$toast.error(`保存任务失败：${error && error.message ? error.message : '未知错误'}`);
      } finally {
        this.taskFormLoading = false;
      }
    },
    async completeTask(taskId) {
      try {
        await this.$store.dispatch('tasks/updateTask', {
          id: taskId,
          task: { status: 'COMPLETED' },
        });
        this.$toast.success('任务已标记为完成');
        this.fetchTasks();
      } catch (error) {
        this.$toast.error(`标记任务失败：${error.message || '未知错误'}`);
      }
    },
    async handleFileUpload({ files, projectId }) {
      this.fileUploadLoading = true;
      try {
        for (const file of files) {
          await this.$store.dispatch('files/uploadProjectFile', {
            file,
            projectId,
          });
        }
        this.$toast.success('文件上传成功');
        this.showFileUpload = false;
        this.fetchFiles();
      } catch (error) {
        this.$toast.error(`文件上传失败：${error.message || '未知错误'}`);
      } finally {
        this.fileUploadLoading = false;
      }
    },
    async downloadFile(fileId) {
      try {
        await this.$store.dispatch('files/downloadFile', fileId);
        this.$toast.success('文件下载已开始');
      } catch (error) {
        this.$toast.error(`下载文件失败：${error.message || '未知错误'}`);
      }
    },
    async deleteFile(fileId) {
      if (confirm('确定要删除此文件吗？')) {
        try {
          await this.$store.dispatch('files/deleteProjectFile', fileId);
          this.$toast.success('文件删除成功');
          this.fetchFiles();
        } catch (error) {
          this.$toast.error(`删除文件失败：${error.message || '未知错误'}`);
        }
      }
    },
    confirmDelete() {
      if (confirm('确定要删除此项目吗？此操作无法撤销。')) {
        this.deleteProject();
      }
    },
    async deleteProject() {
      try {
        await this.$store.dispatch('projects/deleteProject', this.projectId);
        this.$toast.success('项目删除成功');
        this.$router.push('/projects');
      } catch (error) {
        this.$toast.error(`删除项目失败：${error.message || '未知错误'}`);
      }
    },
  },
  created() {
    this.fetchProject();
    this.fetchTasks();
    this.fetchFiles();
    this.fetchTeamMembers(); // 保留这个以获取默认用户
    this.fetchTeamName(); // 添加获取团队名称
  },
};
</script>

<style scoped>
.project-detail {
  padding: 20px;
  max-width: 1000px;
  margin: 0 auto;
}
.project-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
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
.card-footer {
  padding: 15px;
  border-top: 1px solid #eee;
  display: flex;
  gap: 10px;
}
.btn-back,
.btn-delete,
.btn-edit,
.btn-add-task,
.btn-upload-file,
.btn-delete-file {
  padding: 8px 15px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  text-decoration: none;
  color: white;
}
.btn-back {
  background-color: #6c757d;
}
.btn-back:hover {
  background-color: #5a6268;
}
.btn-delete {
  background-color: #dc3545;
}
.btn-delete:hover {
  background-color: #c82333;
}
.btn-edit,
.btn-add-task,
.btn-upload-file {
  background-color: #007bff;
}
.btn-edit:hover,
.btn-add-task:hover,
.btn-upload-file:hover {
  background-color: #0056b3;
}
.form-group {
  margin-bottom: 15px;
}
label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
}
input,
textarea,
select {
  width: 100%;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
}
textarea {
  height: 100px;
}
.error {
  border-color: red;
}
.error-text {
  color: red;
  font-size: 12px;
}
.form-actions {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}
button[type="submit"] {
  background-color: #28a745;
}
button[type="submit"]:hover {
  background-color: #218838;
}
button[type="button"] {
  background-color: #6c757d;
}
button[type="button"]:hover {
  background-color: #5a6268;
}
button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}
.project-tasks,
.project-files {
  margin-top: 20px;
}
.project-tasks ul,
.project-files ul {
  list-style: none;
  padding: 0;
}
.project-tasks li,
.project-files li {
  padding: 5px 0;
}
.project-tasks a,
.project-files a {
  color: #007bff;
  text-decoration: none;
}
.project-tasks a:hover,
.project-files a:hover {
  text-decoration: underline;
}
.loading,
.error-message {
  text-align: center;
  padding: 20px;
  color: #d32f2f;
}
</style>
