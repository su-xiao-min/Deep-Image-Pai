import { defineStore } from 'pinia';

export interface UserInfo {
  id: string;
  username: string;
  isAdmin: boolean;
}

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null as UserInfo | null,
    token: localStorage.getItem('token') || '',
    isLoggedIn: !!localStorage.getItem('token')
  }),
  
  getters: {
    isAdmin: (state) => state.userInfo?.isAdmin || false
  },
  
  actions: {
    // 登录成功
    loginSuccess(token: string, userInfo: UserInfo) {
      this.token = token;
      this.userInfo = userInfo;
      this.isLoggedIn = true;
      localStorage.setItem('token', token);
    },
    
    // 登出
    logout() {
      this.token = '';
      this.userInfo = null;
      this.isLoggedIn = false;
      localStorage.removeItem('token');
    },
    
    // 更新用户信息
    updateUserInfo(userInfo: UserInfo) {
      this.userInfo = userInfo;
    }
  }
});