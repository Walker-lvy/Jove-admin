export interface StoredTokenInfo<T = number> {
  accessToken?: string;
  refreshToken?: string;
  expires?: T;
  avatar?: string;
  username?: string;
  nickname?: string;
  roles?: string[];
  permissions?: string[];
}

export function resolveStoredToken(
  cookieToken?: StoredTokenInfo<number> | null,
  localToken?: StoredTokenInfo<number> | null
) {
  if (hasAccessToken(cookieToken)) return cookieToken;
  if (hasAccessToken(localToken)) return localToken;
  return null;
}

function hasAccessToken(data?: StoredTokenInfo<number> | null) {
  return typeof data?.accessToken === "string" && data.accessToken.length > 0;
}
