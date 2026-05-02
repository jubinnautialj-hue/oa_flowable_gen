<template>
  <div class="profile-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>个人中心</span>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="info">
          <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="100px" style="max-width: 500px">
            <el-form-item label="用户名">
              <el-input v-model="infoForm.username" disabled />
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="infoForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="角色">
              <el-tag v-for="role in userRoles" :key="role.id" type="primary" style="margin-right: 8px">
                {{ role.roleName }}
              </el-tag>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateInfo" :loading="submitLoading">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="修改密码" name="password">
          <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="120px" style="max-width: 500px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdatePassword" :loading="submitLoading">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, FormInstance, FormRules } from 'element-plus'
import { useUserStore } from '@/store/modules/user'
import { getCurrentUserInfo, updateCurrentUserInfo, updateCurrentUserPassword, getUserRoles } from '@/api/user'

const userStore = useUserStore()
const route = useRoute()

const activeTab = ref('info')
const submitLoading = ref(false)
const infoFormRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()

const userRoles = ref<any[]>([])

const infoForm = reactive({
  username: userStore.username || '',
  nickname: userStore.nickname || '',
  email: '',
  phone: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule: any, value: string, callback: any) => {
  if (value && value !== passwordForm.newPassword) {
    callback(new Error('两次输入的新密码不一致'))
  } else {
    callback()
  }
}

const infoRules: FormRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const passwordRules: FormRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const fetchUserInfo = async () => {
  try {
    const res = await getCurrentUserInfo()
    const data = res.data
    if (data) {
      infoForm.username = data.username || ''
      infoForm.nickname = data.nickname || ''
      infoForm.email = data.email || ''
      infoForm.phone = data.phone || ''
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    if (userStore.username) {
      infoForm.username = userStore.username
      infoForm.nickname = userStore.nickname
    }
  }
}

const fetchUserRoles = async () => {
  try {
    const userId = userStore.userId
    if (userId) {
      const res = await getUserRoles(Number(userId))
      userRoles.value = res.data || []
    }
  } catch (error) {
    console.error('获取用户角色失败:', error)
    userRoles.value = userStore.roles?.map((role, index) => ({
      id: index + 1,
      roleName: role
    })) || []
  }
}

const handleUpdateInfo = async () => {
  if (!infoFormRef.value) return
  
  await infoFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await updateCurrentUserInfo({
          nickname: infoForm.nickname,
          email: infoForm.email,
          phone: infoForm.phone
        })
        ElMessage.success('修改成功')
        if (userStore.$patch) {
          userStore.$patch({
            nickname: infoForm.nickname
          })
        }
      } catch (error) {
        console.error('修改用户信息失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleUpdatePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await updateCurrentUserPassword(passwordForm.oldPassword, passwordForm.newPassword)
        ElMessage.success('密码修改成功，请重新登录')
        passwordForm.oldPassword = ''
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
        passwordFormRef.value?.resetFields()
      } catch (error) {
        console.error('修改密码失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

watch(
  () => route.query.tab,
  (tab) => {
    if (tab === 'password') {
      activeTab.value = 'password'
    }
  }
)

onMounted(() => {
  if (route.query.tab === 'password') {
    activeTab.value = 'password'
  }
  fetchUserInfo()
  fetchUserRoles()
})
</script>

<style lang="scss" scoped>
.profile-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
