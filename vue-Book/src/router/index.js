// router/index.js（补充后）
import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/views/Layout/index.vue'
import Home from '@/views/Home/index.vue'
import Login from '@/views/Login/index.vue'
import Register from '@/views/Login/Register.vue'
import CartList from '@/views/CartList/index.vue'
import Checkout from '@/views/Checkout/index.vue'
import Pay from '@/views/Pay/index.vue'
import PayBack from '@/views/Pay/PayBack.vue'
import UserInfo from '@/views/Member/components/UserInfo.vue'
import UserOrder from '@/views/Member/components/UserOrder.vue'
import Member from '@/views/Member/index.vue'



const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: Layout,
      children: [
        { 
          path: '', 
          component: Home 
        },
        { 
          path: 'cartlist', 
          component: CartList 
        },  // 购物车页面
        { 
          path: 'checkout', 
          component: Checkout 
        },  // 结算页面
        {
          path: 'pay',
          component: Pay
        },
        {
          path: 'payback',
          component: PayBack
        },
        {
          path: 'member',
          component: Member,
          children: [
            {
              path: '',
              component: UserInfo
            },
            {
              path: 'userorder',
              component: UserOrder
            }
          ]
        }, 
      ]
     },
    { path: '/login', component: Login },
    { path: '/register', component: Register },
  ]
})


export default router