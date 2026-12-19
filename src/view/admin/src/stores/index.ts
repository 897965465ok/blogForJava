import {defineStore} from "pinia";
import * as BlogApi from "@/api/BlogApi";

export const useStore = defineStore("index", {
    state: () => {
        return {
            sideSwitch: false,
            treeMap: [] as any[],
            userInfo: {} as Record<string, any>
        };
    },
    getters: {
        getUserInfo: state => state.userInfo
    },
    actions: {
        async getRouter() {
            const {result} = await BlogApi.getRouter();
            this.treeMap = Array.isArray(result) ? result : [];
            return this.treeMap;
        },
        setSideSwitch() {
            this.sideSwitch = !this.sideSwitch;
        },
        async setUserInfo(content: any) {
            this.userInfo = content || {};
        },
        auth(perm: string) {
            const roles: string[] = Array.isArray(this.userInfo?.roles) ? this.userInfo.roles : [];
            if (roles.includes("admin")) {
                return true;
            }
            const permissions: string[] = Array.isArray(this.userInfo?.permissions) ? this.userInfo.permissions : [];
            return permissions.includes(perm);
        },
    },
    persist: true,
});
