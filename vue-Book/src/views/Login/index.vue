<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/userStore' 
import LoginDlAmico from '@/assets/images/login-dl-amico.png'

// 引入用户仓库和路由
const UserStore = useUserStore()
const router = useRouter()

// 表单数据
const form = ref({
  userID: 1000000,
  userPassword: 'admin123',
  agree: false // 勾选状态
})

// 表单验证规则
const rules = ref({
  userID: [
    { required: true, message: '用户名不能为空', trigger: 'blur' }
  ],
  userPassword: [
    { required: true, message: '密码不能为空', trigger: 'blur' },
    { min: 6, max: 24, message: '密码长度6-24位', trigger: 'blur' }
  ],
  agree: [
    {
      validator: (rule, value, callback) => {
        if (!value) {
          callback(new Error('请勾选同意条款'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ]
})

// 表单实例
const formRef = ref(null)

// 登录处理
const doLogin = () => {
  const { userID, userPassword } = form.value
  formRef.value.validate(async (valid) => {
    console.log('valid的值为：',valid)
    //valid:所有表单通过校验时才为true
    if (valid) {
      await UserStore.GetUserInfo({
        userID: userID, 
        userPassword :userPassword,
      })
      ElMessage({ type: 'success', message: '登录成功' })
      router.replace({ path: '/' })
    }
  })
}
</script>

<template>
  <div class="login-box">
    <div class="login-container">
      <!-- 左侧图片区 -->
      <div class="image-area">
        <el-image 
          :src="LoginDlAmico"
          alt="登录插图"
          class="login-img"
        />
        <h3>欢迎登录xx图书系统</h3>
        <p>请输入账号密码，登录系统</p>
      </div>
      
      <!-- 右侧表单区 -->
      <div class="form-area">
        <h2>账号登录</h2>
        
        <el-form 
          ref="formRef" 
          :model="form" 
          :rules="rules" 
          class="login-form"
        >
          <!-- 账号输入项 -->
          <el-form-item prop="userID" class="form-item">
            <label class="form-label">账号</label>
            <el-input 
              v-model="form.userID" 
              placeholder="请输入账号" 
              class="form-input"
              type="number"
            ></el-input>
          </el-form-item>
          
          <!-- 密码输入项 -->
          <el-form-item prop="userPassword" class="form-item">
            <label class="form-label">密码</label>
            <el-input 
              v-model="form.userPassword" 
              type="password" 
              placeholder="请输入密码" 
              class="form-input"
            ></el-input>
          </el-form-item>
          
          <!-- 同意条款 -->
          <el-form-item prop="agree" class="agree-item">
            <el-checkbox v-model="form.agree" class="agree-checkbox">
              同意<a href="#" class="link">用户协议</a>和<a href="#" class="link">隐私政策</a>
            </el-checkbox>
          </el-form-item>
          
          <!-- 登录按钮 -->
          <el-form-item class="btn-item">
            <el-button 
              type="primary" 
              class="login-btn"
              @click="doLogin"
            >
              登录
            </el-button>
          </el-form-item>
        </el-form>
        
        <!-- 注册/首页链接 -->
        <div class="link-area">
          <span>没有账号？</span>
          <button class="text-btn" @click="router.push('/register')">立即注册</button>
          <span> | </span>
          <button class="text-btn" @click="router.push('/')">跳转首页</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
// 基础样式
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.login-box {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #1967dd 0%, #c3cfe2 100%);
}

.login-container {
  width: 900px;
  display: flex;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
  overflow: hidden;
}

// 左侧图片区
.image-area {
  width: 50%;
  padding: 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: #f8f9fa;
  
  .login-img {
    width: 80%;
    margin-bottom: 30px;
    border-radius: 8px;
  }
  
  h3 {
    margin: 0 0 10px;
    color: #333;
    font-size: 22px;
  }
  
  p {
    margin: 0;
    color: #666;
    text-align: center;
    font-size: 14px;
    max-width: 80%;
  }
}

// 右侧表单区
.form-area {
  width: 50%;
  padding: 50px 40px;
  
  h2 {
    margin: 0 0 30px;
    color: #333;
    font-size: 24px;
    font-weight: 600;
  }
  
  .login-form {
    width: 100%;
  }
  
  .form-item {
    margin-bottom: 22px;
    
    .form-label {
      display: block;
      margin-bottom: 8px;
      color: #666;
      font-size: 14px;
      font-weight: 500;
    }
    
    .form-input {
      width: 100%;
    }
  }
  
  // 勾选框样式
  .agree-item {
    margin-bottom: 30px;
    
    .agree-checkbox {
      color: #666;
      font-size: 13px;
      
      .link {
        color: #1677ff;
        margin: 0 3px;
        text-decoration: none;
        
        &:hover {
          text-decoration: underline;
        }
      }
    }
  }
  
  // 登录按钮
  .btn-item {
    margin-bottom: 15px;
    
    .login-btn {
      width: 100%;
      height: 46px;
      font-size: 16px;
      font-weight: 500;
    }
  }
  
  // 链接区域
  .link-area {
    text-align: center;
    font-size: 14px;
    color: #666;
    
    .text-btn {
      border: none;
      background: none;
      color: #1677ff;
      cursor: pointer;
      padding: 0 5px;
      
      &:hover {
        color: #0d5bbc;
        text-decoration: underline;
      }
    }
  }
}

// 表单验证提示样式 - 失焦时红色提示
:deep(.el-form-item) {
  &.is-error {
    .el-input__inner {
      border-color: #ff4d4f;
    }
    
    .el-form-item__error {
      color: #ff4d4f;
      font-size: 12px;
      margin-top: 4px;
      display: block;
    }
  }
}

// Element组件样式调整
:deep(.el-form-item__content) {
  margin-left: 0 !important;
}

:deep(.el-input__inner) {
  height: 44px;
  border-radius: 6px;
  border: 1px solid #ddd;
  
  &:focus {
    border-color: #1677ff;
    box-shadow: 0 0 0 2px rgba(22, 119, 255, 0.2);
  }
}

:deep(.el-checkbox__inner) {
  width: 16px;
  height: 16px;
  border-color: #ccc;
  
  &:checked {
    background-color: #52c41a;
    border-color: #52c41a;
  }
}

:deep(.el-button--primary) {
  background-color: #1677ff;
  border-color: #1677ff;
  
  &:hover {
    background-color: #0d5bbc;
    border-color: #0d5bbc;
  }
}
</style>