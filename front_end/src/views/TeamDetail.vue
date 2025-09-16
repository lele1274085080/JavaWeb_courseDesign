<!-- src/views/TeamDetail.vue -->
<template>
  <div class="team-detail">
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <span>Loading team...</span>
    </div>

    <div v-else-if="!team" class="error-state">
      Team not found or you don't have permission to view it.
    </div>

    <div v-else>
      <div class="team-header">
        <div class="team-title">
          <h1>{{ team.name }}</h1>
        </div>

        <div class="team-actions">
          <button class="btn-edit" @click="showEditForm = true">
            <i class="fas fa-edit"></i> Edit Team
          </button>
          <button class="btn-delete" @click="confirmDelete">
            <i class="fas fa-trash"></i> Delete
          </button>
        </div>
      </div>

      <div class="team-description">
        <h3>Description</h3>
        <p>{{ team.description || 'No description provided.' }}</p>
      </div>

      <div class="team-content">
        <div class="content-section members-section">
          <div class="section-header">
            <h2>Members</h2>
            <button class="btn-add" @click="showAddMemberForm = true">
              <i class="fas fa-plus"></i> Add Member
            </button>
          </div>

          <div v-if="membersLoading" class="loading">
            <div class="spinner"></div>
            <span>Loading members...</span>
          </div>

          <div v-else-if="members.length === 0" class="empty-state">
            No members in this team yet.
          </div>

          <div v-else class="member-list">
            <div v-for="member in members" :key="member.id" class="member-item">
              <div class="member-info">
                <div class="member-avatar">
                  {{ getInitials(member.username) }}
                </div>
                <div class="member-details">
                  <div class="member-name">{{ member.username }}</div>
                  <div class="member-email">{{ member.email }}</div>
                </div>
              </div>
              <div class="member-role">
                {{ member.role || 'Member' }}
              </div>
              <div class="member-actions">
                <button
                    class="btn-remove"
                    @click="confirmRemoveMember(member.id)"
                    v-if="currentUser && currentUser.id !== member.id"
                >
                  <i class="fas fa-times"></i>
                </button>
              </div>
            </div>
          </div>
        </div>

        <div class="content-section projects-section">
          <div class="section-header">
            <h2>项目</h2>
            <router-link :to="`/projects/new?teamId=${team.id}`" class="btn-add">
              <i class="fas fa-plus"></i> 创建新项目
            </router-link>
          </div>

          <div v-if="projectsLoading" class="loading">
            <div class="spinner"></div>
            <span>Loading projects...</span>
          </div>

          <div v-else-if="teamProjects.length === 0" class="empty-state">
            No projects in this team yet.
          </div>

          <div v-else class="project-list">
            <div v-for="project in teamProjects" :key="project.id" class="project-item">
              <div class="project-info">
                <div class="project-name">
                  <router-link :to="`/projects/${project.id}`">
                    {{ project.name }}
                  </router-link>
                </div>
                <div class="project-status">
                  <span :class="['status-badge', `status-${project.status.toLowerCase()}`]">
                    {{ project.status }}
                  </span>
                </div>
              </div>
              <div class="project-dates">
                <span>{{ formatDate(project.startDate) }} - {{ formatDate(project.endDate) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-if="showEditForm" class="modal">
        <div class="modal-content">
          <div class="modal-header">
            <h3>Edit Team</h3>
            <button class="btn-close" @click="showEditForm = false">×</button>
          </div>
          <div class="modal-body">
            <form @submit.prevent="updateTeam">
              <div class="form-group">
                <label for="teamName">Team Name</label>
                <input
                    type="text"
                    id="teamName"
                    v-model="editData.name"
                    required
                />
              </div>

              <div class="form-group">
                <label for="teamDescription">Description</label>
                <textarea
                    id="teamDescription"
                    v-model="editData.description"
                    rows="4"
                ></textarea>
              </div>

              <div class="form-actions">
                <button type="button" class="btn-cancel" @click="showEditForm = false">
                  Cancel
                </button>
                <button type="submit" class="btn-save" :disabled="formLoading">
                  {{ formLoading ? 'Saving...' : 'Save Changes' }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>

      <div v-if="showAddMemberForm" class="modal">
        <div class="modal-content">
          <div class="modal-header">
            <h3>Add Team Member</h3>
            <button class="btn-close" @click="showAddMemberForm = false">×</button>
          </div>
          <div class="modal-body">
            <div v-if="availableUsers.length === 0" class="empty-state">
              No users available to add to this team.
            </div>
            <form v-else @submit.prevent="addMember">
              <div class="form-group">
                <label for="userId">User</label>
                <select id="userId" v-model="newMember.userId" required>
                  <option value="" disabled>Select a user</option>
                  <option
                      v-for="user in availableUsers"
                      :key="user.id"
                      :value="user.id"
                  >
                    {{ user.username }} ({{ user.email }})
                  </option>
                </select>
              </div>

              <div class="form-group">
                <label for="role">Role</label>
                <select id="role" v-model="newMember.role">
                  <option value="MEMBER">Member</option>
                  <option value="ADMIN">Admin</option>
                </select>
              </div>

              <div class="form-actions">
                <button type="button" class="btn-cancel" @click="showAddMemberForm = false">
                  Cancel
                </button>
                <button type="submit" class="btn-save" :disabled="formLoading">
                  {{ formLoading ? 'Adding...' : 'Add Member' }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';

export default {
  name: 'TeamDetail',
  data() {
    return {
      loading: false,
      membersLoading: false,
      projectsLoading: false,
      formLoading: false,
      showEditForm: false,
      showAddMemberForm: false,
      editData: {
        name: '',
        description: ''
      },
      newMember: {
        userId: '',
        role: 'MEMBER'
      },
      availableUsers: [],
      teamProjects: []
    };
  },
  computed: {
    ...mapGetters('auth', ['currentUser']),
    ...mapGetters('teams', ['currentTeam', 'teamMembers']),

    teamId() {
      return parseInt(this.$route.params.id);
    },

    team() {
      return this.currentTeam;
    },

    members() {
      return this.teamMembers;
    }
  },
  methods: {
    formatDate(dateString) {
      if (!dateString) return '';
      const date = new Date(dateString);
      return date.toLocaleDateString();
    },

    getInitials(name) {
      if (!name) return '?';
      return name.split(' ')
          .map(part => part.charAt(0).toUpperCase())
          .join('')
          .substring(0, 2);
    },

    async fetchTeam() {
      this.loading = true;
      try {
        await this.$store.dispatch('teams/fetchTeamById', this.teamId);
        if (this.team) {
          this.editData = {
            name: this.team.name,
            description: this.team.description
          };
        }
      } catch (error) {
        console.error('Failed to fetch team:', error);
      } finally {
        this.loading = false;
      }
    },

    async fetchMembers() {
      this.membersLoading = true;
      try {
        await this.$store.dispatch('teams/fetchTeamMembers', this.teamId);
      } catch (error) {
        console.error('Failed to fetch team members:', error);
      } finally {
        this.membersLoading = false;
      }
    },

    async fetchProjects() {
      this.projectsLoading = true;
      try {
        // Assuming there's an API to get projects by team ID
        const response = await this.$store.dispatch('projects/fetchProjectsByTeam', this.teamId);
        this.teamProjects = response || [];
      } catch (error) {
        console.error('Failed to fetch projects:', error);
      } finally {
        this.projectsLoading = false;
      }
    },

    async fetchAvailableUsers() {
      try {
        // Fetch all users who are not already in the team
        const response = await this.$store.dispatch('auth/fetchUsers');
        const users = response || [];
        const memberIds = this.members.map(m => m.id);
        this.availableUsers = users.filter(user => !memberIds.includes(user.id));
      } catch (error) {
        console.error('Failed to fetch available users:', error);
      }
    },

    async updateTeam() {
      this.formLoading = true;
      try {
        await this.$store.dispatch('teams/updateTeam', {
          id: this.teamId,
          team: this.editData
        });
        this.showEditForm = false;
        this.fetchTeam();
      } catch (error) {
        console.error('Failed to update team:', error);
      } finally {
        this.formLoading = false;
      }
    },

    async addMember() {
      this.formLoading = true;
      try {
        await this.$store.dispatch('teams/addMember', {
          teamId: this.teamId,
          userId: this.newMember.userId,
          role: this.newMember.role
        });
        this.showAddMemberForm = false;
        this.newMember = { userId: '', role: 'MEMBER' };
        this.fetchMembers();
      } catch (error) {
        console.error('Failed to add team member:', error);
      } finally {
        this.formLoading = false;
      }
    },

    confirmRemoveMember(userId) {
      if (confirm('Are you sure you want to remove this member from the team?')) {
        this.removeMember(userId);
      }
    },

    async removeMember(userId) {
      try {
        await this.$store.dispatch('teams/removeMember', {
          teamId: this.teamId,
          userId
        });
        this.fetchMembers();
      } catch (error) {
        console.error('Failed to remove team member:', error);
      }
    },

    confirmDelete() {
      if (confirm('Are you sure you want to delete this team? This will also remove all team members and may affect associated projects.')) {
        this.deleteTeam();
      }
    },

    async deleteTeam() {
      try {
        await this.$store.dispatch('teams/deleteTeam', this.teamId);
        this.$router.push('/teams');
      } catch (error) {
        console.error('Failed to delete team:', error);
      }
    }
  },
  created() {
    this.fetchTeam();
    this.fetchMembers();
    this.fetchProjects();
  },
  watch: {
    showAddMemberForm(val) {
      if (val) {
        this.fetchAvailableUsers();
      }
    }
  }
};
</script>

<style scoped>
.team-detail {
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

.team-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.team-title h1 {
  margin: 0;
}

.team-actions {
  display: flex;
  gap: 10px;
}

.btn-edit, .btn-delete {
  padding: 8px 15px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  cursor: pointer;
  border: none;
}

.btn-edit {
  background-color: #f5f5f5;
  color: #333;
}

.btn-delete {
  background-color: #ffebee;
  color: #c62828;
}

.btn-edit i, .btn-delete i {
  margin-right: 5px;
}

.team-description {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.team-description h3 {
  margin-top: 0;
  margin-bottom: 10px;
}

.team-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.content-section {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  margin: 0;
}

.btn-add {
  background-color: #4caf50;
  color: white;
  border: none;
  padding: 8px 15px;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  text-decoration: none;
}

.btn-add i {
  margin-right: 5px;
}

.member-list, .project-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.member-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.member-info {
  display: flex;
  align-items: center;
}

.member-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #4caf50;
  color: white;
  display: flex;
  justify-content: center;
  align-items: center;
  font-weight: bold;
  margin-right: 15px;
}

.member-details {
  display: flex;
  flex-direction: column;
}

.member-name {
  font-weight: 500;
}

.member-email {
  font-size: 14px;
  color: #757575;
}

.member-role {
  font-size: 14px;
  padding: 4px 8px;
  background-color: #e3f2fd;
  color: #1976d2;
  border-radius: 12px;
}

.member-actions .btn-remove {
  background: none;
  border: none;
  color: #f44336;
  cursor: pointer;
  padding: 5px;
}

.project-item {
  padding: 15px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.project-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
}

.project-name a {
  color: #333;
  text-decoration: none;
  font-weight: 500;
}

.project-name a:hover {
  text-decoration: underline;
}

.status-badge {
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

.project-dates {
  font-size: 14px;
  color: #757575;
}

.empty-state {
  text-align: center;
  padding: 20px;
  color: #757575;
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
  width: 500px;
  max-width: 90%;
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

.form-group {
  margin-bottom: 15px;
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

.btn-cancel, .btn-save {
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
