<!-- src/views/TeamList.vue -->
<template>
  <div class="team-list">
    <div class="page-header">
      <h1>团队</h1>
      <router-link to="/teams/new" class="btn-create">
        <i class="fas fa-plus"></i> 新建团队
      </router-link>
    </div>

    <div v-if="loading" class="loading">
      Loading teams...
    </div>

    <div v-else-if="error" class="error-message">
      {{ error }}
    </div>

    <div v-else-if="teams.length === 0" class="empty-state">
      No teams found.
    </div>

    <div v-else class="team-grid">
      <div v-for="team in teams" :key="team.id" class="team-card">
        <h3>{{ team.name }}</h3>
        <p v-if="team.description">{{ team.description }}</p>
        <div class="team-actions">
          <router-link :to="`/teams/${team.id}`" class="btn-view">View</router-link>
          <router-link :to="`/teams/${team.id}/edit`" class="btn-edit">Edit</router-link>
          <button @click="confirmDelete(team)" class="btn-delete">Delete</button>
        </div>
      </div>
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

export default {
  name: 'TeamList',
  data() {
    return {
      pageSize: 10
    };
  },
  computed: {
    ...mapState('teams', ['teams', 'loading', 'error', 'totalTeams', 'currentPage']),
    ...mapGetters('teams', ['allTeams']),

    totalPages() {
      return Math.ceil(this.totalTeams / this.pageSize);
    }
  },
  methods: {
    async fetchTeams(page = 1) {
      try {
        await this.$store.dispatch('teams/fetchTeams', {
          page,
          size: this.pageSize
        });
      } catch (error) {
        console.error('Failed to fetch teams:', error);
      }
    },

    changePage(page) {
      this.fetchTeams(page);
    },

    confirmDelete(team) {
      if (confirm(`Are you sure you want to delete the team "${team.name}"?`)) {
        this.deleteTeam(team.id);
      }
    },

    async deleteTeam(id) {
      try {
        await this.$store.dispatch('teams/deleteTeam', id);
      } catch (error) {
        console.error('Failed to delete team:', error);
      }
    }
  },
  created() {
    this.fetchTeams();
  }
};
</script>

<style scoped>
.team-list {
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

.team-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.team-card {
  border: 1px solid #ddd;
  border-radius: 4px;
  padding: 15px;
  background-color: white;
}

.team-card h3 {
  margin-top: 0;
  margin-bottom: 10px;
}

.team-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 15px;
}

.team-actions a, .team-actions button {
  margin-left: 10px;
  padding: 5px 10px;
  border-radius: 4px;
  text-decoration: none;
  cursor: pointer;
}

.btn-view {
  background-color: #2196f3;
  color: white;
}

.btn-edit {
  background-color: #ff9800;
  color: white;
}

.btn-delete {
  background-color: #f44336;
  color: white;
  border: none;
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
