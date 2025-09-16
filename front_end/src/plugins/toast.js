// src/plugins/toast.js
import { createToastInterface } from 'vue-toastification';
// 或者导入默认实例
import Toast from 'vue-toastification';
import 'vue-toastification/dist/index.css';

const options = {
    position: 'top-right',
    timeout: 3000,
    closeOnClick: true,
    pauseOnHover: true,
    draggable: true,
    draggablePercent: 0.6,
};

export default {
    install(app) {
        const toast = createToastInterface(options);
        // 或者使用默认实例
        // app.use(Toast, options);

        // 正确定义全局属性
        app.config.globalProperties.$toast = {
            success(message) {
                toast.success(message);
            },
            error(message) {
                toast.error(message);
            },
            info(message) {
                toast.info(message);
            },
            warning(message) {
                toast.warning(message);
            }
        };
    }
};
