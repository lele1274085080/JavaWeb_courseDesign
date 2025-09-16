<!-- src/views/ProjectList.vue -->
<template>
  <div class="project-list">
    <div class="page-header">
      <h1>项目</h1>
      <router-link to="/projects/new" class="btn-create">
        <i class="fas fa-plus"></i> 新建项目
      </router-link>
    </div>

    <div class="filters">
      <div class="search-box">
        <input
            type="text"
            v-model="searchQuery"
            placeholder="Search projects..."
            @input="handleSearch"
        />
      </div>

      <div class="filter-group">
        <select v-model="statusFilter" @change="applyFilters">
          <option value="">All Statuses</option>
          <option value="PENDING">Pending</option>
          <option value="INPROGRESS">In Progress</option>
          <option value="COMPLETED">Completed</option>
        </select>
      </div>
    </div>

    <div v-if="errorMessage" class="error-message">
      {{ errorMessage }}
    </div>

    <div v-else-if="loading" class="loading">
      Loading projects...
    </div>

    <div v-else-if="filteredProjects.length === 0" class="empty-state">
      No projects found.
    </div>

    <div v-else class="project-grid">
      <template v-for="project in filteredProjects" :key="project.id">
        <ProjectCard
            v-if="isValidProject(project)"
            :project="project"
        />
      </template>
    </div>

    <div class="pagination" v-if="totalPages > 1">
      <button
          :disabled="currentPage === 1"
          @click="changePage(currentPage - 1)"
      >
        Previous
      </button>

      <span class="page-info">
        Page {{ currentPage }} of {{ totalPages }}
      </span>

      <button
          :disabled="currentPage === totalPages"
          @click="changePage(currentPage + 1)"
      >
        Next
      </button>
    </div>
  </div>
</template>

<script>
import { mapState, mapGetters } from 'vuex';
import ProjectCard from '@/components/ProjectCard.vue';
import debounce from 'lodash/debounce';

export default {
  name: 'ProjectList',
  components: {
    ProjectCard
  },
  data() {
    return {
      searchQuery: '',
      statusFilter: '',
      pageSize: 12,
      debouncedSearch: null,
      errorMessage: null  // 改名为errorMessage，避免与store中的error冲突
    };
  },
  computed: {
    ...mapState('projects', ['projects', 'loading', 'totalProjects', 'currentPage', 'error']),
    ...mapGetters('projects', ['allProjects']),

    filteredProjects() {
      if (!Array.isArray(this.projects)) {
        return [];
      }

      let result = this.projects.filter(p => this.isValidProject(p));

      if (this.searchQuery) {
        const query = this.searchQuery.toLowerCase();
        result = result.filter(project =>
            project.name && project.name.toLowerCase().includes(query) ||
            (project.description && project.description.toLowerCase().includes(query))
        );
      }

      if (this.statusFilter) {
        result = result.filter(project => project.status === this.statusFilter);
      }

      return result;
    },

    totalPages() {
      return Math.ceil(this.totalProjects / this.pageSize);
    }
  },
  methods: {
    isValidProject(project) {
      return project && typeof project === 'object' && project.id;
    },

    handleSearch() {
      this.debouncedSearch();
    },

    applyFilters() {
      this.fetchProjects(1);
    },

    async fetchProjects(page) {
      try {
        this.errorMessage = null;
        await this.$store.dispatch('projects/fetchProjects', {
          page,
          size: this.pageSize
        });

        // 如果store中有错误，显示在组件中
        if (this.error) {
          this.errorMessage = this.error;
        }
      } catch (error) {
        console.error('Failed to fetch projects:', error);
        this.errorMessage = 'Failed to load projects. Please try again later.';
      }
    },

    changePage(page) {
      this.fetchProjects(page);
    }
  },
  created() {
    // 创建debounced函数
    this.debouncedSearch = debounce(() => {
      this.applyFilters();
    }, 300);

    this.fetchProjects(1);
  },
  watch: {
    // 监听store中的error变化
    error(newError) {
      if (newError) {
        this.errorMessage = newError;
      }
    }
  }
};
</script>

<style scoped>
.project-list {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.btn-create {
  background-color: #4caf50;
  color: white;
  padding: 10px 15px;
  border-radius: 4px;
  text-decoration: none;
  display: flex;
  align-items: center;
}

.btn-create i {
  margin-right: 5px;
}

.filters {
  display: flex;
  margin-bottom: 20px;
}

.search-box {
  flex: 1;
  margin-right: 15px;
}

.search-box input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.filter-group select {
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: white;
}

.project-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.loading, .empty-state {
  text-align: center;
  padding: 40px;
  color: #757575;
}

.error-message {
  color: #d32f2f;
  background-color: #ffebee;
  padding: 15px;
  border-radius: 4px;
  margin-bottom: 20px;
  text-align: center;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 30px;
}

.pagination button {
  padding: 8px 15px;
  background-color: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
}

.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  margin: 0 15px;
}
</style>
