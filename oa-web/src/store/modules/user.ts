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

const normalizeKey = (key: string): string => {
  let normalized = key
  if (normalized.startsWith('@/')) {
    normalized = normalized.substring(2)
  } else if (normalized.startsWith('/src/')) {
    normalized = normalized.substring(5)
  } else if (normalized.startsWith('src/')) {
    normalized = normalized.substring(4)
  }
  if (normalized.startsWith('views/')) {
    normalized = normalized.substring(6)
  }
  if (normalized.endsWith('.vue')) {
    normalized = normalized.slice(0, -4)
  }
  if (normalized.endsWith('/index')) {
    normalized = normalized.slice(0, -6)
  }
  return normalized
}

const normalizePath = (path: string): string => {
  let normalized = path
  if (normalized.startsWith('/')) {
    normalized = normalized.substring(1)
  }
  if (normalized.endsWith('/index')) {
    normalized = normalized.slice(0, -6)
  }
  return normalized
}

const getComponent = (componentPath: string) => {
  if (!componentPath) {
    return () => import('@/views/error/404.vue')
  }
  
  const targetPath = normalizePath(componentPath)
  const keys = Object.keys(modules)
  
  for (const key of keys) {
    const normalizedKey = normalizeKey(key)
    if (normalizedKey === targetPath) {
      console.log(`Component found: ${componentPath} -> ${key}`)
      return modules[key]
    }
  }
  
  const searchPath = targetPath.endsWith('/index') ? targetPath : `${targetPath}/index`
  const searchPathWithoutIndex = targetPath.endsWith('/index') ? targetPath.slice(0, -6) : targetPath
  
  for (const key of keys) {
    if (key.includes(searchPath) || key.includes(searchPathWithoutIndex)) {
      if (key.endsWith('.vue')) {
        console.log(`Component found (fallback): ${componentPath} -> ${key}`)
        return modules[key]
      }
    }
  }
  
  console.warn(`Component not found: ${componentPath}`)
  console.warn('Target path:', targetPath)
  console.warn('Available modules:', keys)
  return () => import('@/views/error/404.vue')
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
              route.component = getComponent(item.component)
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
        path: '/404',
        name: 'NotFound',
        component: () => import('@/views/error/404.vue'),
        meta: { title: '404', hidden: true }
      })
      routeList.push({
        path: '/:pathMatch(.*)*',
        redirect: '/404'
      })

      return routeList
    }
  }
})
