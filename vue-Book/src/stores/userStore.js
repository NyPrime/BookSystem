import { login } from "@/apis/UserApis";
import { defineStore } from "pinia";
import { ref, computed,watchEffect } from "vue";
import { useRouter } from "vue-router";

export const useUserStore = defineStore("user", () => { 
    // 初始化用户信息结构（与后端返回字段匹配，添加类型默认值）
    const UserInfo = ref({
      userID: 0,          // 数字类型（后端返回1000000）
      userName: "",       // 字符串（如'admin'）
      userPassword: "",   // 密码字段
      userType: "",       // 用户类型（如'店长'）
      token: ""           // JWT令牌
    });
    // 用户token验证
    // 登录时间戳（用于计算超时）
    const loginTime = ref(0); 
    // Token有效期（与后端JwtUtils保持一致：24小时）
    const TOKEN_EXPIRE_HOURS = 24; 
    const router = useRouter();

    // 计算属性：判断用户是否已登录（token存在且未过期）
    const isLogin = computed(() => {
        return !!UserInfo.value.token && !isTokenExpired.value;
    });

    // 计算属性：判断Token是否过期
    const isTokenExpired = computed(() => {
        // 若token不存在 → 过期
        if (!UserInfo.value.token) return true;
        // 若loginTime为0（初始值，未登录或未恢复）→ 暂不判定为过期（避免误判）
        if (loginTime.value === 0) return false; 
        // 正常计算过期时间
        const now = Date.now();
        const expireMs = TOKEN_EXPIRE_HOURS * 60 * 60 * 1000;
        return now - loginTime.value > expireMs;
    });

    //定义获取接口数据的action
    const GetUserInfo = async ({ userID, userPassword }) => {
      try {
        const res = await login({ userID, userPassword });
        console.log("用户信息为：",res.userInfo);
        
        // 解构后端返回的用户信息（严格匹配字段名）
        const { userID: resUserId, userName, userPassword: resPwd, userType } = res.userInfo;
        
        // 更新用户信息（仅保留必要字段，密码字段可选处理）
        UserInfo.value = {
            userID: resUserId,
            userName,
            userPassword: resPwd || "", // 可选：如果后端返回密码，这里保留（不推荐）
            userType,
            token: res.token // 后端返回的JWT令牌
        };
        // 记录登录时间（当前时间戳）
        loginTime.value = Date.now();
        console.log(`用户${userName}登录成功，Token有效期至:`, new Date(loginTime.value + TOKEN_EXPIRE_HOURS * 60 * 60 * 1000).toLocaleString());
        router.push("/"); // 登录成功跳转首页

      } catch (error) {
        console.error("登录失败：", error.response?.data || error.message);
        throw error; // 抛出错误，让组件捕获并显示提示
      }
    }

    // 退出时清除用户信息的action
    const ClearUserInfo = () => {
        // 重置为初始状态（避免残留数据）
      UserInfo.value = {
        userID: 0,
        userName: "",
        userPassword: "",
        userType: "",
        token: ""
      };
      loginTime.value = 0;
      router.push("/login");
      console.log("用户已退出登录");
    }

      // 初始化检查：使用watchEffect确保在状态恢复后执行
    watchEffect(() => {
        // 当UserInfo.token或loginTime变化时（包括从localStorage恢复后），执行检查
        // 仅当token存在且loginTime非0（已恢复）时，才检查过期
        if (UserInfo.value.token && loginTime.value !== 0) {
            if (isTokenExpired.value) {
                ClearUserInfo();
                alert("登录已过期，请重新登录");
            } else {
                console.log(`当前登录用户：${UserInfo.value.userName}，Token有效`);
            }
        }
    });

    //3.以对象的形式返回action和state
    return {
        UserInfo,
        isLogin,         // 对外提供“是否登录”的状态
        isTokenExpired,  // 对外提供“Token是否过期”的状态
        GetUserInfo,
        ClearUserInfo
    }
},{
    persist: {
        key: "bookstore_user_auth", // 存储键名（避免与其他项目冲突）
        storage: localStorage,
        paths: [
            "UserInfo.userID", 
            "UserInfo.userName", 
            "UserInfo.userType", 
            "UserInfo.token", 
            "loginTime"
        // 注意：排除userPassword，避免密码持久化存储
        ],
        // 确保持久化数据正确序列化/反序列化
        serializer: {
            // 存储时将数据转为JSON字符串
            serialize: (value) => JSON.stringify(value),
            // 读取时将JSON字符串解析为对象
            deserialize: (value) => JSON.parse(value)
        }
    }
});