<template>
  <div class="login-wrap">
    <div class="login-box">
      <div class="left">
        <h1>便民钟点工服务匹配管理系统</h1>
        <p class="sub">按技能标签、服务半径、可服务时间与用户评价做多条件筛选，再按综合权重排序推荐</p>
        <ul>
          <li>居民：发布需求 → 查看候选 → 下单 → 模拟支付 → 评价</li>
          <li>钟点工：维护资质技能时段 → 接单 → 履约 → 查看收入</li>
          <li>管理员：资质审核 → 订单调度 → 投诉处理 → 运营看板</li>
        </ul>
        <p class="tip">本系统支付、实名与健康证核验均为模拟业务流程，不接入真实第三方支付</p>
      </div>

      <div class="right">
        <el-tabs v-model="tab" stretch>
          <el-tab-pane label="登录" name="login">
            <el-form :model="form" label-position="top" @submit.prevent>
              <el-form-item label="手机号">
                <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" clearable />
              </el-form-item>
              <el-form-item label="密码">
                <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password @keyup.enter="doLogin" />
              </el-form-item>
              <el-button type="primary" class="full" :loading="loading" @click="doLogin">登 录</el-button>
            </el-form>

            <div class="quick">
              <span class="muted">演示账号：</span>
              <el-link type="success" @click="fill('13800000001', '居民')">居民</el-link>
              <el-link type="warning" @click="fill('13800000002', '钟点工')">钟点工</el-link>
              <el-link type="danger" @click="fill('13800000000', '管理员')">管理员</el-link>
            </div>
          </el-tab-pane>

          <el-tab-pane label="注册" name="register">
            <el-form :model="reg" label-position="top" @submit.prevent>
              <el-form-item label="手机号">
                <el-input v-model="reg.phone" maxlength="11" placeholder="11 位手机号" />
              </el-form-item>
              <el-form-item label="密码">
                <el-input v-model="reg.password" type="password" placeholder="6—20 位" show-password />
              </el-form-item>
              <el-form-item label="身份">
                <el-radio-group v-model="reg.roleCode">
                  <el-radio-button value="RESIDENT">居民</el-radio-button>
                  <el-radio-button value="WORKER">钟点工</el-radio-button>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="验证码（系统内模拟下发）">
                <el-input v-model="reg.smsCode" placeholder="页面直接展示：123456" />
              </el-form-item>
              <el-button type="primary" class="full" :loading="loading" @click="doRegister">注 册</el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '@/api'
import { useUserStore } from '@/stores/user'

const r = useRouter()
const user = useUserStore()
const tab = ref('login')
const loading = ref(false)
const form = reactive({ phone: '13800000001', password: '123456' })
const reg = reactive({ phone: '', password: '', roleCode: 'RESIDENT', smsCode: '123456' })

function fill(phone, who) {
  form.phone = phone
  form.password = '123456'
  ElMessage.info(`已填入${who}演示账号，点击“登录”即可`)
}

async function doLogin() {
  if (!form.phone || !form.password) return ElMessage.warning('请填写手机号与密码')
  loading.value = true
  try {
    const data = await authApi.login({ phone: form.phone, password: form.password })
    user.setLogin(data)
    ElMessage.success(`欢迎回来，${data.nickname}`)
    r.replace('/app/home')
  } finally {
    loading.value = false
  }
}

async function doRegister() {
  if (!reg.phone || !reg.password) return ElMessage.warning('手机号与密码不能为空')
  if (reg.smsCode !== '123456') return ElMessage.warning('验证码不正确（演示环境固定为 123456）')
  loading.value = true
  try {
    // 表单只有手机号/口令/身份/验证码，昵称由后端按手机号后四位生成，这里不再拼参数
    await authApi.register(reg)
    ElMessage.success('注册成功，请登录')
    form.phone = reg.phone
    tab.value = 'login'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrap {
  height: 100vh;
  background: linear-gradient(120deg, #0f2b46 0%, #134e7d 45%, #1c6ea4 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}
.login-box {
  width: 900px;
  min-height: 480px;
  background: #fff;
  border-radius: 12px;
  display: flex;
  overflow: hidden;
  box-shadow: 0 18px 50px rgba(0, 0, 0, 0.25);
}
.left {
  flex: 1.1;
  padding: 44px 40px;
  background: #0f2b46;
  color: #fff;
}
.left h1 {
  font-size: 24px;
  margin: 0 0 12px;
  line-height: 1.4;
}
.left .sub {
  color: #9fc3e0;
  font-size: 13px;
  line-height: 1.7;
  margin-bottom: 20px;
}
.left ul {
  color: #cfe4f5;
  font-size: 13px;
  line-height: 2;
  padding-left: 18px;
}
.left .tip {
  margin-top: 24px;
  font-size: 12px;
  color: #7ea6c6;
  line-height: 1.6;
}
.right {
  width: 380px;
  padding: 34px 34px 20px;
}
.full {
  width: 100%;
  margin-top: 6px;
}
.quick {
  margin-top: 16px;
  display: flex;
  gap: 10px;
  align-items: center;
  font-size: 12px;
}
</style>
