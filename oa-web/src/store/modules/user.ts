import { defineStore } from 'pinia'
import { RouteRecordRaw } from 'vue-router'
import { login, logout, getUserMenu } from '@/api/user'
import { getToken, setToken, removeToken, getUserId, setUserId, removeUserId } from '@/utils/auth'

const modules = import.meta.glob('@/views/**/*.vue')

interface MenuItem {
  id: number
  parentId: number
  menuName: string
  menuType: string
  path: string
  component: string
  icon: string
  sort: number
  perms: string
  status: number
  visible: number
  children?: MenuItem[]
}

interface UserState {
  token: string
  userId: string | null
  username: string
  nickname: string
  avatar: string
  roles: string[]
  menus: MenuItem[]
  dynamicRoutes: RouteRecordRaw[]
}

export const useUserStore = defineStore('user', {
  state: (): UserState => ({
    token: getToken() || '',
    userId: getUserId(),
    username: '',
    nickname: '',
    avatar: '',
    roles: [],
    menus: [],
    dynamicRoutes: []
  }),

  actions: {
    async login(userInfo: { username: string; password: string }) {
      const { username, password } = userInfo
      const res = await login({ username: username.trim(), password: password })
      const { token, userId, username: uname, nickname, avatar, roles } = res.data
      this.token = token
      this.userId = String(userId)
      this.username = uname
      this.nickname = nickname
      this.avatar = avatar || ''
      this.roles = roles || []
      setToken(token)
      setUserId(String(userId))
      return res
    },

    async getUserInfo() {
      const res = await getUserMenu()
      this.menus = res.data || []
      this.dynamicRoutes = this.generateRoutes(res.data || [])
      return res
    },

    async logout() {
      try {
        await logout()
      } finally {
        this.resetToken()
      }
    },

    resetToken() {
      this.token = ''
      this.userId = null
      this.username = ''
      this.nickname = ''
      this.avatar = ''
      this.roles = []
      this.menus = []
      this.dynamicRoutes = []
      removeToken()
      removeUserId()
    },

    generateRoutes(menus: MenuItem[]): RouteRecordRaw[] {
      const routeList: RouteRecordRaw[] = []
      
      const layout = () => import('@/layout/index.vue')

      const filterRoutes = (menuList: MenuItem[]): RouteRecordRaw[] => {
        return menuList
          .filter(item => item.menuType !== 'button' && item.visible === 1)
          .map(item => {
            const route: RouteRecordRaw = {
              path: item.path,
              name: item.path.replace(/\//g, '-').slice(1),
              meta: {
                title: item.menuName,
                icon: item.icon,
                hidden: item.visible === 0
              }
            }

            if (item.menuType === 'catalog') {
              route.redirect = item.children && item.children.length > 0 ? item.children[0].path : undefined
              route.children = item.children ? filterRoutes(item.children) : []
            } else if (item.menuType === 'menu') {
              const componentPath = `../views/${item.component}.vue`
              route.component = modules[`/src/views/${item.component}.vue`]
            }

            return route
          })
      }

      const mainRoute: RouteRecordRaw = {
        path: '/',
        component: layout,
        redirect: '/workbench',
        children: [
          ...filterRoutes(menus),
          {
            path: '/system/profile',
            name: 'Profile',
            component: () => import('@/views/system/profile/index.vue'),
            meta: { title: '个人中心', hidden: true }
          }
        ]
      }

      routeList.push(mainRoute)
      routeList.push({
        path: '/:pathMatch(.*)*',
        redirect: '/404'
      })

      return routeList
    }
  }
})
