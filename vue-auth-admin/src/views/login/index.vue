<template>
  <div class="login-page" @mousemove="onMouseMove">
    <!-- Left: Characters -->
    <div class="characters-panel">
      <div class="brand">
        <span class="brand-icon"><Sparkles :size="16" /></span>
        <span>统一认证中心</span>
      </div>

      <div class="characters-stage">
        <div class="characters-container">
          <div class="char purple" :style="purpleStyle">
            <div class="eyes" :style="purpleEyesStyle">
              <div class="eye"><div class="pupil" :style="purplePupilStyle" /></div>
              <div class="eye"><div class="pupil" :style="purplePupilStyle" /></div>
            </div>
          </div>
          <div class="char black" :style="blackStyle">
            <div class="eyes" :style="blackEyesStyle">
              <div class="eye"><div class="pupil" :style="blackPupilStyle" /></div>
              <div class="eye"><div class="pupil" :style="blackPupilStyle" /></div>
            </div>
          </div>
          <div class="char orange" :style="orangeStyle">
            <div class="eyes" :style="orangeEyesStyle">
              <div class="pupil-dot" />
              <div class="pupil-dot" />
            </div>
          </div>
          <div class="char yellow" :style="yellowStyle">
            <div class="eyes" :style="yellowEyesStyle">
              <div class="pupil-dot" />
              <div class="pupil-dot" />
            </div>
            <div class="mouth" :style="yellowMouthStyle" />
          </div>
        </div>
      </div>

      <div class="footer-links">
        <a href="#">隐私政策</a>
        <a href="#">服务条款</a>
        <a href="#">联系我们</a>
      </div>
    </div>

    <!-- Right: Login Form -->
    <div class="form-panel">
      <div class="form-wrapper">
        <div class="mobile-brand">
          <span class="brand-icon"><Sparkles :size="16" /></span>
          <span>统一认证中心</span>
        </div>

        <div class="form-header">
          <h1>欢迎回来！</h1>
          <p>请输入您的账号信息</p>
        </div>

        <form @submit.prevent="handleLogin" class="login-form">
          <div class="field">
            <label>用户名</label>
            <input
              v-model="form.username"
              type="text"
              placeholder="请输入用户名"
              @focus="onFocus"
              @blur="onBlur"
            />
          </div>

          <div class="field">
            <label>密码</label>
            <div class="password-wrap">
              <input
                v-model="form.password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="请输入密码"
                @focus="onFocus"
                @blur="onBlur"
              />
              <button type="button" class="toggle-pwd" @click="showPassword = !showPassword">
                <EyeOff :size="20" v-if="showPassword" />
                <Eye :size="20" v-else />
              </button>
            </div>
          </div>

          <div class="options">
            <label class="remember">
              <input type="checkbox" v-model="remember" />
              <span>记住我</span>
            </label>
            <a href="#" class="forgot">忘记密码？</a>
          </div>

          <div v-if="error" class="error-msg">{{ error }}</div>

          <button type="submit" class="submit-btn" :disabled="loading">
            {{ loading ? '登录中...' : '登 录' }}
          </button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { login } from '@/api/auth'
import { ElMessage } from 'element-plus'
import { Sparkles, Eye, EyeOff } from 'lucide-vue-next'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const form = reactive({ username: '', password: '' })
const showPassword = ref(false)
const remember = ref(false)
const loading = ref(false)
const error = ref('')

const mouseX = ref(0)
const mouseY = ref(0)

function onMouseMove(e) { mouseX.value = e.clientX; mouseY.value = e.clientY }

// Blinking
const isBlinking = reactive({ purple: false, black: false })
let blinkTimers = []

function scheduleBlink(color) {
  const next = () => {
    const delay = Math.random() * 4000 + 3000
    return setTimeout(() => {
      isBlinking[color] = true
      setTimeout(() => { isBlinking[color] = false; blinkTimers.push(scheduleBlink(color)) }, 150)
    }, delay)
  }
  return next()
}

onMounted(() => {
  blinkTimers.push(scheduleBlink('purple'))
  blinkTimers.push(scheduleBlink('black'))
})
onUnmounted(() => { blinkTimers.forEach(clearTimeout) })

// Input focus
const isFocus = ref(false)
function onFocus() { isFocus.value = true }
function onBlur() { isFocus.value = false }

const pwVisible = computed(() => form.password.length > 0 && showPassword.value)

// Simple position calculation
function calcLook(offsetX, offsetY) {
  const dx = mouseX.value - offsetX
  const dy = mouseY.value - offsetY
  return {
    faceX: Math.max(-15, Math.min(15, dx / 30)),
    faceY: Math.max(-10, Math.min(10, dy / 40)),
    skew: Math.max(-6, Math.min(6, -dx / 120)),
  }
}

function charStyle(cx, baseH) {
  const look = calcLook(window.innerWidth / 2 - 250 + cx, window.innerHeight / 2)
  const h = isFocus.value ? baseH + 30 : baseH
  let t = `skewX(${look.skew}deg)`
  if (pwVisible.value) t = 'skewX(0deg)'
  return { transform: t, height: `${h}px` }
}

const purpleStyle = computed(() => charStyle(70 + 90, 400))
const blackStyle = computed(() => charStyle(210 + 70, 310))
const orangeStyle = computed(() => charStyle(0 + 110, 200))
const yellowStyle = computed(() => charStyle(310 + 70, 230))

function eyesStyle(baseLeft, baseTop) {
  const look = calcLook(250, 200)
  if (pwVisible.value) return { left: '10px', top: '30px' }
  return { left: `${baseLeft + look.faceX}px`, top: `${baseTop + look.faceY}px` }
}

const purpleEyesStyle = computed(() => eyesStyle(45, 40))
const blackEyesStyle = computed(() => eyesStyle(26, 32))
const orangeEyesStyle = computed(() => eyesStyle(82, 90))
const yellowEyesStyle = computed(() => eyesStyle(52, 40))

const purplePupilStyle = computed(() => ({
  transform: pwVisible.value ? 'translate(-2px, -2px)' : (isBlinking.purple ? 'scaleY(0.1)' : 'translate(0,0)'),
  transition: 'transform 0.1s ease-out',
}))
const blackPupilStyle = computed(() => ({
  transform: pwVisible.value ? 'translate(-2px, -2px)' : (isBlinking.black ? 'scaleY(0.1)' : 'translate(0,0)'),
  transition: 'transform 0.1s ease-out',
}))

const yellowMouthStyle = computed(() => ({
  left: pwVisible.value ? '10px' : '40px',
  top: '88px',
}))

async function handleLogin() {
  if (!form.username || !form.password) { error.value = '请输入用户名和密码'; return }
  loading.value = true; error.value = ''
  try {
    const res = await login({ username: form.username, password: form.password, clientType: 'WEB' })
    userStore.setToken(res.data.token)
    await userStore.fetchUserInfo()
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/dashboard')
  } catch (e) {
    error.value = e?.response?.data?.msg || e.message || '用户名或密码错误'
  } finally { loading.value = false }
}
</script>

<style scoped>
.login-page {
  display: grid; min-height: 100vh;
  grid-template-columns: 1fr 1fr;
}
@media (max-width: 1023px) { .login-page { grid-template-columns: 1fr; } }

.characters-panel {
  display: flex; flex-direction: column; justify-content: space-between;
  padding: 48px; background: linear-gradient(135deg, #6366f1, #4f46e5, #4338ca);
  position: relative; overflow: hidden;
}
.characters-panel::before {
  content: ''; position: absolute; inset: 0;
  background-image: radial-gradient(rgba(255,255,255,0.05) 1px, transparent 1px);
  background-size: 20px 20px;
}
.brand { display: flex; align-items: center; gap: 8px; font-size: 18px; font-weight: 600; color: white; z-index: 2; }
.brand-icon { width: 32px; height: 32px; background: rgba(255,255,255,0.1); backdrop-filter: blur(8px); border-radius: 8px; display: flex; align-items: center; justify-content: center; }

.characters-stage { display: flex; align-items: flex-end; justify-content: center; height: 500px; z-index: 2; }
.characters-container { position: relative; width: 500px; height: 400px; }

.char { position: absolute; bottom: 0; border-radius: 10px 10px 0 0; transition: all 0.5s ease-out; }
.eyes { position: absolute; display: flex; gap: 16px; transition: all 0.5s ease-out; }
.eye { width: 18px; height: 18px; background: white; border-radius: 50%; display: flex; align-items: center; justify-content: center; }
.pupil { width: 7px; height: 7px; background: #2D2D2D; border-radius: 50%; }
.pupil-dot { width: 12px; height: 12px; background: #2D2D2D; border-radius: 50%; }
.mouth { width: 80px; height: 4px; background: #2D2D2D; border-radius: 4px; position: absolute; transition: all 0.2s; }

.purple { width: 180px; background: #6C3FF5; z-index: 1; left: 70px; }
.black { width: 140px; background: #2D2D2D; z-index: 2; border-radius: 8px 8px 0 0; left: 210px; }
.orange { width: 220px; background: #FF9B6B; z-index: 3; border-radius: 110px 110px 0 0; left: 0; }
.yellow { width: 140px; background: #E8D754; z-index: 4; border-radius: 70px 70px 0 0; left: 310px; }

.footer-links { display: flex; gap: 32px; font-size: 14px; z-index: 2; }
.footer-links a { color: rgba(255,255,255,0.6); text-decoration: none; }
.footer-links a:hover { color: white; }

.form-panel { display: flex; align-items: center; justify-content: center; padding: 32px; }
.form-wrapper { width: 100%; max-width: 420px; }

.mobile-brand { display: none; align-items: center; justify-content: center; gap: 8px; font-size: 18px; font-weight: 600; margin-bottom: 48px; }
@media (max-width: 1023px) { .mobile-brand { display: flex; } .characters-panel { display: none; } }

.form-header { text-align: center; margin-bottom: 40px; }
.form-header h1 { font-size: 28px; font-weight: 700; color: #1a1a1a; margin-bottom: 8px; }
.form-header p { font-size: 14px; color: #666; }

.login-form { display: flex; flex-direction: column; gap: 20px; }
.field { display: flex; flex-direction: column; gap: 6px; }
.field label { font-size: 14px; font-weight: 500; color: #333; }
.field input { height: 48px; padding: 0 14px; border: 1px solid #d0d5dd; border-radius: 8px; font-size: 15px; outline: none; transition: border 0.2s; }
.field input:focus { border-color: #6366f1; }
.password-wrap { position: relative; }
.password-wrap input { width: 100%; padding-right: 44px; }
.toggle-pwd { position: absolute; right: 12px; top: 50%; transform: translateY(-50%); background: none; border: none; cursor: pointer; color: #999; padding: 0; }
.toggle-pwd:hover { color: #333; }
.options { display: flex; align-items: center; justify-content: space-between; }
.remember { display: flex; align-items: center; gap: 8px; font-size: 14px; cursor: pointer; color: #555; }
.remember input { width: 16px; height: 16px; accent-color: #6366f1; }
.forgot { font-size: 14px; color: #6366f1; text-decoration: none; font-weight: 500; }
.forgot:hover { text-decoration: underline; }
.error-msg { padding: 10px 14px; font-size: 13px; color: #ef4444; background: #fef2f2; border: 1px solid #fecaca; border-radius: 8px; }
.submit-btn { height: 48px; border: none; border-radius: 8px; background: #6366f1; color: white; font-size: 16px; font-weight: 600; cursor: pointer; transition: background 0.2s; }
.submit-btn:hover { background: #4f46e5; }
.submit-btn:disabled { opacity: 0.6; cursor: not-allowed; }
</style>
