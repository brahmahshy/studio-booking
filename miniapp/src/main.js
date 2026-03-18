import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './src/router'
import uviewPlus from 'uview-plus'

import './src/styles/common.scss'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)
app.use(uviewPlus)

app.mount('#app')
