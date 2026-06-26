// Common
export interface R<T = any> {
  code: number;
  msg: string;
  data: T;
}

export interface PageQuery {
  pageNum?: number;
  pageSize?: number;
  orderByColumn?: string;
  isAsc?: "asc" | "desc";
}

export interface PageResult<T> {
  list: T[];
  total: number;
}

// Auth
export interface LoginParams {
  username: string;
  password: string;
  code?: string;
  uuid?: string;
}

export interface LoginResult {
  token: string;
  needChangePassword: boolean;
}

export interface CaptchaResult {
  enabled: boolean;
  uuid?: string;
  img?: string;
}

export interface UserInfo {
  user: {
    userId: number;
    username: string;
    nickname: string;
    avatar: string;
    deptId: number;
    needChangePassword: boolean;
  };
  roles: string[];
  permissions: string[];
}

// User
export interface SysUser {
  id: number;
  deptId: number;
  deptName?: string;
  username: string;
  nickname: string;
  email: string;
  phone: string;
  gender: number;
  avatar?: string;
  status: number;
  createTime: string;
  remark?: string;
}

export interface SysUserDetail {
  user: SysUser;
  roles: { id: number; roleName: string; roleKey: string }[];
  posts: { id: number; postCode: string; postName: string }[];
  allRoles: { id: number; roleName: string; roleKey: string }[];
  allPosts: { id: number; postCode: string; postName: string }[];
}

export interface SysUserForm {
  id?: number;
  deptId: number;
  username: string;
  password?: string;
  nickname: string;
  email: string;
  phone: string;
  gender: number;
  status: number;
  remark?: string;
  roleIds: number[];
  postIds: number[];
}

export interface SysUserQuery extends PageQuery {
  deptId?: number;
  status?: number;
  keyword?: string;
}

// Role
export interface SysRole {
  id: number;
  roleName: string;
  roleKey: string;
  sort: number;
  dataScope: number;
  status: number;
  remark?: string;
  createTime: string;
}

export interface SysRoleForm {
  id?: number;
  roleName: string;
  roleKey: string;
  sort: number;
  dataScope: number;
  status: number;
  remark?: string;
  menuIds?: number[];
  deptIds?: number[];
}

export interface SysRoleQuery extends PageQuery {
  roleName?: string;
  roleKey?: string;
  status?: number;
}

// Menu
export interface SysMenu {
  id: number;
  parentId: number;
  menuName: string;
  menuType: string;
  path: string;
  component: string;
  permission: string;
  icon: string;
  sort: number;
  visible: number;
  status: number;
  isFrame: number;
  isCache: number;
  queryParam: string;
  children?: SysMenu[];
}

export interface SysMenuForm {
  id?: number;
  parentId: number;
  menuName: string;
  menuType: string;
  path: string;
  component: string;
  permission: string;
  icon: string;
  sort: number;
  visible: number;
  status: number;
  isFrame: number;
  isCache: number;
  queryParam: string;
}

export interface SysMenuQuery extends PageQuery {
  menuName?: string;
  status?: number;
  parentId?: number;
}

export interface SysMenuTreeSelect {
  id: number;
  label: string;
  children?: SysMenuTreeSelect[];
}

// Dept
export interface SysDept {
  id: number;
  parentId: number;
  ancestors: string;
  deptName: string;
  sort: number;
  leader: string;
  leaderId: number;
  phone: string;
  email: string;
  status: number;
  createTime: string;
  children?: SysDept[];
}

export interface SysDeptForm {
  id?: number;
  parentId: number;
  deptName: string;
  sort: number;
  leader: string;
  leaderId: number;
  phone: string;
  email: string;
  status: number;
}

export interface SysDeptQuery {
  deptName?: string;
  status?: number;
}

// Post
export interface SysPost {
  id: number;
  postCode: string;
  postName: string;
  sort: number;
  status: number;
  remark: string;
  createTime: string;
}

export interface SysPostForm {
  id?: number;
  postCode: string;
  postName: string;
  sort: number;
  status: number;
  remark?: string;
}

// Dict
export interface SysDict {
  id: number;
  parentId: number;
  nodeType: number;
  dictName: string;
  dictType: string;
  dictValue: string;
  cssClass: string;
  listClass: string;
  sort: number;
  status: number;
  isDefault: number;
  isSystem: number;
  remark: string;
  createBy?: string;
  createTime: string;
  children?: SysDict[];
}

export interface SysDictForm {
  id?: number;
  parentId?: number;
  nodeType?: number;
  dictName: string;
  dictType?: string;
  dictValue?: string;
  cssClass?: string;
  listClass?: string;
  sort: number;
  status: number;
  isDefault: number;
  remark?: string;
}

export interface SysDictQuery extends PageQuery {
  dictName?: string;
  dictType?: string;
  parentId?: number;
  nodeType?: number;
  status?: number;
}

// Config
export interface SysConfig {
  id: number;
  configName: string;
  configKey: string;
  configValue: string;
  configType: string;
  remark: string;
  createBy?: string;
  createTime: string;
}

export interface SysConfigForm {
  id?: number;
  configName: string;
  configKey: string;
  configValue: string;
  configType: string;
  remark?: string;
}

export interface SysConfigQuery extends PageQuery {
  configName?: string;
  configKey?: string;
  configType?: string;
}

// Log
export interface SysOperLog {
  id: number;
  title: string;
  businessType: number;
  method: string;
  requestMethod: string;
  operName: string;
  operUrl: string;
  operIp: string;
  operLocation: string;
  operParam: string;
  jsonResult: string;
  status: number;
  errorMsg: string;
  operTime: string;
  costTime: number;
}

export interface SysLoginLog {
  id: number;
  username: string;
  ipaddr: string;
  loginLocation: string;
  browser: string;
  os: string;
  status: number;
  msg: string;
  loginTime: string;
}

export interface SysOperLogQuery extends PageQuery {
  title?: string;
  operName?: string;
  businessType?: number;
  status?: number;
}

export interface SysLoginLogQuery extends PageQuery {
  username?: string;
  ipaddr?: string;
  status?: number;
}

// File
export interface SysFile {
  id: number;
  bizModule: string;
  bizId: string;
  originalName: string;
  storedName: string;
  filePath: string;
  fileSize: number;
  fileType: string;
  fileSuffix: string;
  storageType: string;
  url: string;
  createBy: string;
  createTime: string;
}

// Message
export type ReceiverType = "ALL" | "USER" | "DEPT";
export type SendType = "INSTANT" | "SCHEDULED";
export type SendStatus =
  | "DRAFT"
  | "PENDING"
  | "SENDING"
  | "SENT"
  | "CANCELLED"
  | "FAILED";
export type PushStatus = "PENDING" | "SUCCESS" | "FAILED";

export interface MessageDetailVo {
  id: number;
  title: string;
  content: string;
  msgCategory: string;
  senderId: number;
  senderName: string;
  link: string;
  receiverType: ReceiverType;
  receiverIds: number[];
  sendType: SendType;
  scheduledTime: string;
  sendStatus: SendStatus;
  createTime: string;
  updateTime: string;
  receiverCount: number;
  pushSuccess: number;
  pushPending: number;
  pushFailed: number;
  revokedCount: number;
  readCount: number;
}

export interface ReceiverDetailVo {
  id: number;
  messageId: number;
  userId: number;
  title?: string;
  content?: string;
  msgCategory?: string;
  link?: string;
  username?: string;
  nickname?: string;
  deptId?: number;
  deptName?: string;
  pushStatus: PushStatus;
  pushChannel: string;
  pushTime: string;
  isRead: number;
  readTime: string;
  isRevoked: number;
  revokeTime: string;
}

export interface SendMessageForm {
  title: string;
  content: string;
  msgCategory?: string;
  receiverType: ReceiverType;
  receiverIds?: number[];
  link?: string;
  sendType?: SendType;
  scheduledTime?: string;
}

export interface MessageQuery {
  title?: string;
  msgCategory?: string;
  sendType?: SendType;
  sendStatus?: SendStatus;
  senderId?: number;
  isRead?: number;
}

// Job
export interface SysJob {
  id: number;
  jobName: string;
  jobGroup: string;
  invokeTarget: string;
  cronExpression: string;
  misfirePolicy: number;
  concurrent: number;
  status: number;
  remark: string;
  createBy?: string;
  createTime: string;
  updateBy?: string;
  updateTime: string;
}

export interface SysJobForm {
  id?: number;
  jobName: string;
  jobGroup: string;
  invokeTarget: string;
  cronExpression: string;
  misfirePolicy: number;
  concurrent: number;
  status: number;
  remark?: string;
}

export interface SysJobLog {
  id: number;
  jobName: string;
  jobGroup: string;
  invokeTarget: string;
  jobMessage: string;
  status: number;
  exceptionInfo: string;
  createTime: string;
}
