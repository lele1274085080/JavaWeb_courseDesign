<!-- src/components/FileUpload.vue -->
<template>
  <div class="file-upload">
    <div class="upload-area" @click="triggerFileInput" @dragover.prevent @drop.prevent="handleDrop">
      <input
          type="file"
          ref="fileInput"
          @change="handleFileChange"
          :multiple="multiple"
          style="display: none"
      />

      <div v-if="!loading" class="upload-content">
        <i class="fas fa-cloud-upload-alt"></i>
        <p>Drag files here or click to upload</p>
        <span class="upload-hint">{{ multiple ? 'You can upload multiple files' : 'Only single file allowed' }}</span>
      </div>

      <div v-else class="upload-loading">
        <div class="spinner"></div>
        <p>Uploading...</p>
      </div>
    </div>

    <div v-if="selectedFiles.length > 0" class="selected-files">
      <div v-for="(file, index) in selectedFiles" :key="index" class="file-item">
        <div class="file-info">
          <i class="fas fa-file"></i>
          <span>{{ file.name }}</span>
        </div>
        <button class="btn-remove" @click="removeFile(index)">
          <i class="fas fa-times"></i>
        </button>
      </div>

      <div class="upload-actions">
        <button class="btn-upload" @click="uploadFiles" :disabled="loading">
          {{ loading ? 'Uploading...' : 'Upload Files' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'FileUpload',
  props: {
    projectId: {
      type: Number,
      required: true
    },
    multiple: {
      type: Boolean,
      default: false
    },
    loading: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      selectedFiles: []
    };
  },
  methods: {
    triggerFileInput() {
      this.$refs.fileInput.click();
    },
    handleFileChange(event) {
      const files = event.target.files;
      if (!files || files.length === 0) return;

      if (this.multiple) {
        this.selectedFiles = [...this.selectedFiles, ...Array.from(files)];
      } else {
        this.selectedFiles = [files[0]];
      }

      // Reset file input
      this.$refs.fileInput.value = '';
    },
    handleDrop(event) {
      const files = event.dataTransfer.files;
      if (!files || files.length === 0) return;

      if (this.multiple) {
        this.selectedFiles = [...this.selectedFiles, ...Array.from(files)];
      } else {
        this.selectedFiles = [files[0]];
      }
    },
    removeFile(index) {
      this.selectedFiles.splice(index, 1);
    },
    uploadFiles() {
      if (this.selectedFiles.length === 0) return;

      this.$emit('upload', {
        files: this.selectedFiles,
        projectId: this.projectId
      });

      // Clear selected files after upload initiated
      this.selectedFiles = [];
    }
  }
};
</script>

<style scoped>
.file-upload {
  margin-bottom: 20px;
}

.upload-area {
  border: 2px dashed #ddd;
  border-radius: 8px;
  padding: 30px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-area:hover {
  border-color: #4caf50;
}

.upload-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.upload-content i {
  font-size: 48px;
  color: #4caf50;
  margin-bottom: 15px;
}

.upload-hint {
  font-size: 14px;
  color: #757575;
  margin-top: 10px;
}

.upload-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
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

.selected-files {
  margin-top: 20px;
}

.file-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: white;
  border-radius: 4px;
  padding: 10px 15px;
  margin-bottom: 10px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.file-info {
  display: flex;
  align-items: center;
}

.file-info i {
  margin-right: 10px;
  color: #757575;
}

.btn-remove {
  background: none;
  border: none;
  color: #f44336;
  cursor: pointer;
  padding: 5px;
}

.upload-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 15px;
}

.btn-upload {
  background-color: #4caf50;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
}

.btn-upload:disabled {
  background-color: #a5d6a7;
  cursor: not-allowed;
}
</style>
