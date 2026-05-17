//封装倒计时逻辑函数
import { ref, computed, onUnmounted } from 'vue'
import dayjs from 'dayjs'

export const useCountDown = () => {
    //1.响应式数据
    let timer = null
    const time = ref(0)
    //格式化时间为mm-ss
    const formatTime = computed(() => dayjs.unix(time.value).format('mm分ss秒') )
    //2.倒计时逻辑
    const start = currentTime => {
        //开始到技术的逻辑(每隔一秒-1)
        time.value = currentTime
        timer = setInterval(() => {
            time.value--
        },1000)
    }
    //组件销毁时，清除定时器
    onUnmounted(() => {
        timer && clearInterval(timer)
    })
    return {
        formatTime,
        start
    }
}