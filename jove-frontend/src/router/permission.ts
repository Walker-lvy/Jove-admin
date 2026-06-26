import { cloneDeep, intersection } from "@pureadmin/utils";
import type { RouteRecordRaw } from "vue-router";

interface PermissionContext {
  roles?: string[];
  permissions?: string[];
}

const ALL_PERMISSION = "*:*:*";

export function canAccessRoute(
  route: RouteRecordRaw,
  context: PermissionContext
) {
  const roles = context.roles ?? [];
  const permissions = context.permissions ?? [];
  const routeRoles = route.meta?.roles as string[] | undefined;
  const routeAuths = route.meta?.auths as string[] | undefined;

  const roleAllowed =
    !routeRoles?.length || intersection(routeRoles, roles).length > 0;
  const authAllowed =
    !routeAuths?.length ||
    permissions.includes(ALL_PERMISSION) ||
    routeAuths.some(auth => permissions.includes(auth));

  return roleAllowed && authAllowed;
}

export function filterPermissionTree<T extends RouteRecordRaw>(
  routes: T[],
  context: PermissionContext
): T[] {
  return cloneDeep(routes)
    .filter(route => canAccessRoute(route, context))
    .map(route => {
      if (route.children?.length) {
        route.children = filterPermissionTree(route.children as T[], context);
      }
      return route;
    })
    .filter(route => {
      if (route.children) return route.children.length > 0;
      return true;
    });
}
