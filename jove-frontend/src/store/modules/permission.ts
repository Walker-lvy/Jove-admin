import { defineStore } from "pinia";
import {
  type cacheType,
  store,
  ascending,
  getKeyList,
  filterTree,
  constantMenus,
  filterNoPermissionTree,
  formatFlatteningRoutes
} from "../utils";
import { useMultiTagsStoreHook } from "./multiTags";
import { currentMenuTree } from "@/api/system/menu";
import type { SysMenu } from "@/api/system/types";
import type { RouteRecordRaw } from "vue-router";

function sortMenus(menus: SysMenu[] = []) {
  return [...menus].sort(
    (a, b) => (a.sort ?? 0) - (b.sort ?? 0) || a.id - b.id
  );
}

function joinPath(parentPath: string, childPath: string) {
  const parent = parentPath.endsWith("/")
    ? parentPath.slice(0, -1)
    : parentPath;
  const child = childPath.startsWith("/") ? childPath.slice(1) : childPath;
  return `${parent}/${child}`.replace(/\/+/g, "/");
}

function normalizePath(menu: SysMenu, parentPath = "") {
  const path = menu.path || "";
  if (!path) {
    return "";
  }
  if (path.startsWith("/")) {
    return path;
  }
  if (parentPath) {
    return joinPath(parentPath, path);
  }
  if (menu.parentId === 0) {
    return `/${path}`;
  }
  return path;
}

export const usePermissionStore = defineStore("pure-permission", {
  state: () => ({
    constantMenus,
    wholeMenus: [],
    flatteningRoutes: [],
    cachePageList: []
  }),
  actions: {
    convertMenuToRoutes(menus: SysMenu[], parentPath = ""): RouteRecordRaw[] {
      return sortMenus(menus)
        .filter(menu => menu.menuType !== "F")
        .map(menu => {
          const currentPath = normalizePath(menu, parentPath);
          // 仅当后端返回了非空 children 时才递归，叶子菜单不设 children
          // 避免 filterChildrenTree 将 children=[] 的叶子菜单误杀
          const childRoutes = menu.children?.length
            ? this.convertMenuToRoutes(menu.children, currentPath)
            : [];

          const route: RouteRecordRaw = {
            path: currentPath,
            name: `Menu${menu.id}`,
            meta: {
              title: menu.menuName,
              icon: menu.icon,
              rank: menu.sort,
              showLink: menu.visible === 0,
              showParent: menu.menuType === "M",
              // 数据库语义：isCache 0=缓存, 1=不缓存；isFrame 0=外链, 1=非外链
              keepAlive: menu.isCache === 0,
              frameSrc: menu.isFrame === 0 ? menu.path : undefined,
              auths: menu.permission ? [menu.permission] : undefined
            },
            component: menu.component as any,
            // 叶子菜单 children 设为 undefined，避免 filterChildrenTree 误杀
            children: childRoutes.length ? childRoutes : undefined
          };

          return route;
        });
    },
    async generateRoutes() {
      const menuTree = (await currentMenuTree()) ?? [];
      return this.convertMenuToRoutes(menuTree);
    },
    handleWholeMenus(routes: any[]) {
      const homeMenus = this.constantMenus.filter(
        (route: any) => route.name === "Home"
      );
      const menuRoutes = routes?.length ? homeMenus.concat(routes) : homeMenus;

      this.wholeMenus = filterNoPermissionTree(
        filterTree(ascending(menuRoutes))
      );
      this.flatteningRoutes = formatFlatteningRoutes(menuRoutes as any);
    },
    clearCache() {
      let cacheLength = this.cachePageList.length;
      const nameList = getKeyList(useMultiTagsStoreHook().multiTags, "name");
      while (cacheLength > 0) {
        nameList.findIndex(v => v === this.cachePageList[cacheLength - 1]) ===
          -1 &&
          this.cachePageList.splice(
            this.cachePageList.indexOf(this.cachePageList[cacheLength - 1]),
            1
          );
        cacheLength--;
      }
    },
    cacheOperate({ mode, name }: cacheType) {
      const delIndex = this.cachePageList.findIndex(v => v === name);
      switch (mode) {
        case "refresh":
          this.cachePageList = this.cachePageList.filter(v => v !== name);
          this.clearCache();
          break;
        case "add":
          this.cachePageList.push(name);
          break;
        case "delete":
          delIndex !== -1 && this.cachePageList.splice(delIndex, 1);
          this.clearCache();
          break;
      }
    },
    clearAllCachePage() {
      this.wholeMenus = [];
      this.cachePageList = [];
    }
  }
});

export function usePermissionStoreHook() {
  return usePermissionStore(store);
}
