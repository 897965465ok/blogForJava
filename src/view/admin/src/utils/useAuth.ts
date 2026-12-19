
/*["blog:list",
    "admin:list",
    "article:list",
    "user:list",
    "role:list",
    "tag:list",
    "article:query",
    "article:edit",
    "article:plus",
    "article:delete",
    "menu:query",
    "menu:plus",
    "menu:delete",
    "menu:edit",
    "user:query",
    "user:plus",
    "user:edit",
    "user:delete",
    "role:plus",
    "role:delete",
    "role:query",
    "role:edit",
    "tags:plus",
    "tags:delete",
    "tags:query",
    "tags:edit"]*/



export function useAuth(perms: string): boolean {
    try {
        const raw = localStorage.getItem("index");
        if (!raw) {
            return false;
        }
        const parsed = JSON.parse(raw);
        const userInfo = parsed?.userInfo;
        const permissions: string[] = Array.isArray(userInfo?.permissions) ? userInfo.permissions : [];
        const roles: string[] = Array.isArray(userInfo?.roles) ? userInfo.roles : [];
        if (roles.includes("admin")) {
            return true;
        }
        return permissions.includes(perms);
    } catch {
        return false;
    }
}