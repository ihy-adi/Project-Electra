import { getJson, sendForm, sendJson } from '../http'

export type Me = { displayName: string; admin: boolean }

export const whoAmI = () => getJson<Me>('/api/auth/me')

export const logIn = (email: string, password: string) =>
  sendForm('/api/auth/login', new URLSearchParams({ email, password }))

export const logOut = () => sendJson('POST', '/api/auth/logout')

export const register = (account: { inviteCode: string; email: string; password: string; displayName: string }) =>
  sendJson('POST', '/api/auth/register', account)
