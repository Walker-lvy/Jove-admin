export interface ListItem {
  avatar: string;
  title: string;
  datetime: string;
  type: string;
  description: string;
  status?: "primary" | "success" | "warning" | "info" | "danger";
  extra?: string;
}

// 历史假数据已废弃，铃铛通知数据改为从 useMessageStore 实时获取
// 保留类型导出以兼容旧引用
export const noticesData: never[] = [];
