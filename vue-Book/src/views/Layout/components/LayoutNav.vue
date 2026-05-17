<script setup>
import HeaderCart from './HeaderCart.vue';
import { useUserStore } from '@/stores/userStore';
import { useRouter } from 'vue-router';

const userStore = useUserStore()
const router = useRouter()

const confirm = () => {
  //退出登录业务逻辑实现
  //1.清除数据
  userStore.ClearUserInfo()
  //2.跳转到登录页
  router.push('/login')
}

</script>

<template>
  <nav class="app-topnav">
    <h1 class="logo">
        <RouterLink to="/">一鸣书店</RouterLink>
    </h1>
    <div class="container">
      <ul>
        <template v-if="userStore.UserInfo.token">
          <li><a href="javascript:;"><i class="iconfont icon-user"></i>{{ userStore.UserInfo.userName }}</a></li>
          <li>
            <el-popconfirm @confirm="confirm" title="确认退出吗?" confirm-button-text="确认" cancel-button-text="取消">
              <template #reference>
                <a href="javascript:;">退出登录</a>
              </template>
            </el-popconfirm>
          </li>
          <li><a href="javascript:;" @click="router.push('/member')">会员中心</a></li>
          <li><a href="javascript:;"><HeaderCart/></a></li>
        </template>
        <template v-else>
          <li><a href="javascript:;" @click="router.push('/login')">请先登录</a></li>
        </template>
      </ul>
    </div>
  </nav>
</template>


<style scoped lang="scss">
.app-topnav {
  display: flex;
  align-items: center;
  justify-content: space-between; /* 关键：让两个子元素分别居左、居右 */
  padding: 0 40px;
  height: 80px;
  background: #021950;

  /* Logo 样式保持不变 */
  .logo {
    margin-left: 100px;
    width: 120px;
    a {
      display: block;
      height: 132px;
      background: url('@/assets/images/logo.png') no-repeat left center / contain;
      text-indent: -9999px;
    }
  }

  /* 用户信息容器 样式保持不变 */
  .container {
    ul {
      display: flex;
      align-items: center;
      gap: 20px;
      justify-content: flex-end; /* 确保内部元素靠右（可选，因父容器已居右） */

      li {
        a {
          color: #cdcdcd;
          font-size: 16px;
          transition: color 0.3s;

          &:hover {
            color: white;
          }

          i {
            margin-right: 10px;
            font-size: 18px;
          }
        }

        ~li a {
          border-left: 2px solid #666;
          padding-left: 20px;
        }
      }
    }
  }
}
</style>