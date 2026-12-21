<template>
  <div class="login-wrap">
    <div class="login-box">
      <div class="left">
        <div class="brand">
          <div class="logo">便</div>
          <div>
            <h1>便民钟点工</h1>
            <p class="sub">专业家政服务预约平台</p>
          </div>
        </div>
        <p class="slogan">品质服务 · 安心到家</p>
        <p class="copyright">© 2026 便民钟点工服务匹配平台</p>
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
          </el-tab-pane>

          <el-tab-pane label="注册" name="register">
            <el-form :model="reg" label-position="top" @submit.prevent>
              <el-form-item label="手机号">
                <el-input v-model="reg.phone" maxlength="11" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="验证码">
                <div class="sms-row">
                  <el-input v-model="reg.smsCode" maxlength="6" placeholder="请输入验证码" />
                  <el-button :disabled="countdown > 0" @click="sendCode">
                    {{ countdown > 0 ? `${countdown}s 后重发` : '获取验证码' }}
                  </el-button>
                </div>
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
const countdown = ref(0)
let timer = null
const form = reactive({ phone: '', password: '' })
const reg = reactive({ phone: '', password: '', roleCode: 'RESIDENT', smsCode: '' })

/** 获取短信验证码（倒计时 60 秒） */
function sendCode() {
  if (!/^1[3-9]\d{9}$/.test(reg.phone)) return ElMessage.warning('请先输入正确的手机号')
  reg.smsCode = '123456'
  countdown.value = 60
  ElMessage.success('验证码已发送，请注意查收')
  timer = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) clearInterval(timer)
  }, 1000)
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
  if (!reg.smsCode) return ElMessage.warning('请输入短信验证码')
  loading.value = true
  try {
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
  width: 860px;
  min-height: 460px;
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
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.brand {
  display: flex;
  align-items: center;
  gap: 14px;
}
.logo {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  background: linear-gradient(135deg, #409eff, #1c6ea4);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 700;
}
.left h1 {
  font-size: 22px;
  margin: 0;
}
.left .sub {
  margin: 4px 0 0;
  color: #9fc3e0;
  font-size: 13px;
}
.left .slogan {
  font-size: 26px;
  letter-spacing: 4px;
  color: #dbeaf7;
  margin: 0;
}
.left .copyright {
  font-size: 12px;
  color: #7ea6c6;
  margin: 0;
}
.right {
  width: 380px;
  padding: 34px 34px 20px;
}
.full {
  width: 100%;
  margin-top: 6px;
}
.sms-row {
  display: flex;
  gap: 8px;
  width: 100%;
}
</style>