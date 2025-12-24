import { createApp } from 'vue';
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import App from './App.vue';
import './style.css';
import axios from 'axios';

const app = createApp(App);

// 配置axios
axios.defaults.baseURL = 'http://localhost:8080/financial';
axios.defaults.headers.post['Content-Type'] = 'application/json';

// 将axios添加到全局属性
app.config.globalProperties.$http = axios;

app.use(ElementPlus);
app.mount('#app');