const TokenKey = 'oa_token'
const UserIdKey = 'oa_user_id'

export function getToken(): string | null {
  return localStorage.getItem(TokenKey)
}

export function setToken(token: string): void {
  localStorage.setItem(TokenKey, token)
}

export function removeToken(): void {
  localStorage.removeItem(TokenKey)
}

export function getUserId(): string | null {
  return localStorage.getItem(UserIdKey)
}

export function setUserId(userId: string): void {
  localStorage.setItem(UserIdKey, userId)
}

export function removeUserId(): void {
  localStorage.removeItem(UserIdKey)
}
