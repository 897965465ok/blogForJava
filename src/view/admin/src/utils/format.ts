export function formatDateTime(val: any): string {
  if (!val) return "-";
  const d = new Date(val);
  if (Number.isNaN(d.getTime())) return String(val);
  const pad = (n: number) => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

export function isDateField(prop: string): boolean {
  if (!prop) return false;
  return (
    prop.endsWith("At") ||
    prop.endsWith("Time") ||
    prop.endsWith("time") ||
    prop.endsWith("Date")
  );
}

export function formatCellValue(row: Record<string, any>, prop: string): string {
  const val = row?.[prop];
  if (val === null || val === undefined || val === "") return "-";
  if (isDateField(prop)) return formatDateTime(val);
  if (prop === "sex") {
    if (String(val) === "0") return "男";
    if (String(val) === "1") return "女";
    return "未知";
  }
  return String(val);
}

export function getStatusMeta(val: any): { text: string; type: "success" | "danger" | "info" } {
  if (String(val) === "1") return { text: "正常", type: "success" };
  if (String(val) === "0") return { text: "停用", type: "danger" };
  return { text: String(val ?? "-"), type: "info" };
}
