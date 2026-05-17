<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import RegisterZcPana from '@/assets/images/login-zc-pana1.png'

const router = useRouter()

// 表单数据
const form = ref({
  User_ID: '',
  Nickname: '',
  Password: '',
  ConfirmPassword: ''
})

// 表单验证规则
const rules = ref({
  User_ID: [
    { required: true, message: '账号不能为空', trigger: 'blur' }
  ],
  Nickname: [
    { required: true, message: '昵称不能为空', trigger: 'blur' }
  ],
  Password: [
    { required: true, message: '密码不能为空', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ],
  ConfirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (value !== form.value.Password) {
          callback(new Error('两次密码输入不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
})

// 表单实例
const formRef = ref(null)

// 注册处理
const doRegister = () => {
  formRef.value.validate(valid => {
    if (valid) {
      // 实际项目中这里会调用注册接口
      ElMessage({ type: 'success', message: '注册成功' })
      router.push('/login')
    }
  })
}
</script>

<template>
  <div class="login-box">
    <!-- 主容器 -->
    <div class="login-container">
      
      <!-- 左侧表单区（注册表单） -->
      <div class="form-area">
        <!-- 标题 -->
        <h2>账号注册</h2>
        
        <el-form 
          ref="formRef" 
          :model="form" 
          :rules="rules" 
          class="register-form"
        >
          <!-- 账号输入框 -->
          <el-form-item prop="User_ID" class="form-item">
            <label class="form-label">账号</label>
            <el-input 
              v-model="form.User_ID" 
              placeholder="请设置账号" 
              class="form-input"
            ></el-input>
          </el-form-item>
          
          <!-- 昵称输入框 -->
          <el-form-item prop="Nickname" class="form-item">
            <label class="form-label">昵称</label>
            <el-input 
              v-model="form.Nickname" 
              placeholder="请输入昵称" 
              class="form-input"
            ></el-input>
          </el-form-item>
          
          <!-- 密码输入框 -->
          <el-form-item prop="Password" class="form-item">
            <label class="form-label">设置密码</label>
            <el-input 
              v-model="form.Password" 
              type="password" 
              placeholder="请设置密码（6-20位）" 
              class="form-input"
            ></el-input>
          </el-form-item>
          
          <!-- 确认密码输入框 -->
          <el-form-item prop="ConfirmPassword" class="form-item">
            <label class="form-label">确认密码</label>
            <el-input 
              v-model="form.ConfirmPassword" 
              type="password" 
              placeholder="请再次输入密码" 
              class="form-input"
            ></el-input>
          </el-form-item>
          
          <!-- 注册按钮 -->
          <el-form-item class="btn-item">
            <button 
              class="register-btn"
              @click="doRegister"
            >
              注册
            </button>
          </el-form-item>
          
          <!-- 登录链接 -->
          <div class="link-area">
            <span>已有账号？</span>
            <button 
              class="text-btn"
              @click="router.push('/login')"
            >
              立即登录
            </button>
            <span> | </span>
            <button 
              class="text-btn"
              @click="router.push('/')"
            >
              跳转首页
            </button>
          </div>
        </el-form>
      </div>
      
      <!-- 右侧图片区 -->
      <div class="image-area">
        <el-image 
          class="register-img"
          :src="RegisterZcPana"
          alt="注册插图"
        />
        <h3>创建账号</h3>
        <p>注册新账号，开启全新体验</p>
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
  background: linear-gradient(135deg, #f5f7fa 0%, #0062ff 100%);
}

.login-container {
  width: 900px;
  display: flex;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
  overflow: hidden;
}

// 左侧表单区
.form-area {
  width: 50%;
  padding: 50px 40px;
  
  h2 {
    margin: 0 0 30px;
    color: #333;
    font-size: 24px;
    font-weight: 600;
  }
  
  .register-form {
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
  
  // 注册按钮
  .btn-item {
    margin-bottom: 15px;
    
    .register-btn {
      width: 100%;
      height: 46px;
      background-color: #4285f4;
      color: white;
      border: none;
      border-radius: 6px;
      font-size: 16px;
      font-weight: 500;
      cursor: pointer;
      transition: all 0.2s;
      
      &:hover {
        background-color: #3367d6;
        transform: translateY(-1px);
        box-shadow: 0 2px 8px rgba(66, 133, 244, 0.3);
      }
      
      &:active {
        transform: translateY(0);
      }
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
      color: #4285f4;
      cursor: pointer;
      padding: 0 5px;
      
      &:hover {
        color: #3367d6;
        text-decoration: underline;
      }
    }
  }
}

// 右侧图片区
.image-area {
  width: 50%;
  padding: 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: #f8f9fa;
  
  .register-img {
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

// 表单验证样式（失焦红色提示）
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
    border-color: #4285f4;
    box-shadow: 0 0 0 2px rgba(66, 133, 244, 0.2);
  }
}
</style>