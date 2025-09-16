<template>
  <div class="new-project-container">
    <div class="page-header">
      <h1>创建新的项目</h1>
    </div>
    <ProjectForm
        @submit="handleSubmit"
        @cancel="handleCancel"
        :teams="teams"
        :loading="loading"
    />
  </div>
</template>

<script>
import ProjectForm from '@/components/ProjectForm.vue';
import projectService from '@/services/projectService';
import teamService from '@/services/teamService';

export default {
  name: 'NewProject',
  components: {
    ProjectForm
  },
  data() {
    return {
      loading: false,
      teams: []
    };
  },
  methods: {
    async handleSubmit(projectData) {
      this.loading = true;
      try {
        // 验证必要字段
        if (!projectData.name || !projectData.startDate || !projectData.endDate) {
          alert('Project name, start date and end date are required');
          this.loading = false;
          return;
        }

        // 转换数据格式以匹配后端API期望的格式
        const formattedData = {
          name: projectData.name,
          description: projectData.description || '',
          start_date: projectData.startDate,
          end_date: projectData.endDate,
          status: projectData.status || 'PENDING',
          priority: projectData.priority || 'MEDIUM',
          team_id: projectData.teamId || null,
          budget: projectData.budget || 0,
          is_public: projectData.isPublic || false,
          creator_id: parseInt(localStorage.getItem('userId')) || 1
        };

        console.log('Submitting project data:', formattedData);

        const response = await projectService.createProject(formattedData);
        console.log('Project created successfully:', response);
        this.$router.push('/projects');
      } catch (error) {
        console.error('Failed to save project:', error);
        alert('Failed to create project. Please try again.');
      } finally {
        this.loading = false;
      }
    },
    handleCancel() {
      if (this.$route.query.teamId) {
        this.$router.push(`/teams/${this.$route.query.teamId}`);
      } else {
        this.$router.push('/projects');
      }
    },
    async fetchTeams() {
      try {
        const response = await teamService.getTeams();
        this.teams = response.data || [];
      } catch (error) {
        console.error('Failed to load teams:', error);
        this.teams = [];
      }
    }
  },
  created() {
    this.fetchTeams();
  }
};
</script>

<style scoped>
.new-project-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

h1 {
  margin: 0;
}
</style>
