import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import store from './store';
import toastPlugin from './plugins/toast';
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

const app = createApp(App);

app.use(store);
app.use(router);
app.use(toastPlugin);
app.use(ElementPlus);

app.mount('#app');
