// store/index.js
import { createStore } from 'vuex'
import auth from './modules/auth'
import projects from './modules/projects.js'
import tasks from './modules/tasks.js'
import teams from './modules/teams.js'
import files from './modules/files';
export default createStore({
    modules: {
        auth,
        projects,
        tasks,
        teams,
        files
    }
})
