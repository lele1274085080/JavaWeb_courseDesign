<template>
  <div class="team-edit-container">
    <h2 class="page-title">{{ isNewTeam ? '创建团队' : '编辑团队' }}</h2>

    <el-form :model="teamForm" :rules="rules" ref="teamForm" label-width="100px">
      <el-form-item label="团队名称" prop="name">
        <el-input v-model="teamForm.name" placeholder="请输入团队名称"></el-input>
      </el-form-item>

      <el-form-item label="团队描述" prop="description">
        <el-input
            v-model="teamForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入团队描述"
        ></el-input>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="submitForm" :loading="loading">保存</el-button>
        <el-button @click="goBack">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex';

export default {
  name: 'TeamEdit',
  data() {
    return {
      teamForm: {
        name: '',
        description: ''
      },
      rules: {
        name: [
          { required: true, message: '请输入团队名称', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        description: [
          { max: 500, message: '长度不能超过 500 个字符', trigger: 'blur' }
        ]
      }
    };
  },
  computed: {
    ...mapState('teams', ['loading', 'error']),
    teamId() {
      return this.$route.params.id;
    },
    isNewTeam() {
      return !this.teamId || this.teamId === 'new';
    }
  },
  created() {
    if (!this.isNewTeam) {
      this.fetchTeamData();
    }
  },
  methods: {
    ...mapActions('teams', ['fetchTeamById', 'createTeam', 'updateTeam']),

    async fetchTeamData() {
      try {
        const team = await this.fetchTeamById(this.teamId);
        this.teamForm.name = team.name;
        this.teamForm.description = team.description;
      } catch (error) {
        this.$message.error('获取团队信息失败');
        console.error(error);
      }
    },

    submitForm() {
      this.$refs.teamForm.validate(async (valid) => {
        if (!valid) return;

        try {
          if (this.isNewTeam) {
            await this.createTeam({
              name: this.teamForm.name,
              description: this.teamForm.description,
              create_time: new Date(),
              update_time: new Date()
            });
            this.$message.success('创建团队成功');
          } else {
            await this.updateTeam({
              id: this.teamId,
              team: {
                name: this.teamForm.name,
                description: this.teamForm.description,
                update_time: new Date()
              }
            });
            this.$message.success('更新团队成功');
          }
          this.goBack();
        } catch (error) {
          this.$message.error(this.isNewTeam ? '创建团队失败' : '更新团队失败');
          console.error(error);
        }
      });
    },

    goBack() {
      if (this.isNewTeam) {
        this.$router.push('/teams');
      } else {
        this.$router.push(`/teams/${this.teamId}`);
      }
    }
  }
};
</script>

<style scoped>
.team-edit-container {
  max-width: 800px;
  margin: 20px auto;
  padding: 20px;
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.page-title {
  margin-bottom: 20px;
  font-size: 22px;
  color: #303133;
}
</style>
