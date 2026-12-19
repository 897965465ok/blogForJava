import { api } from "@/api/index";

export const getDashboardStats = async () => {
  const { data } = await api.get("v1/dashboard/stats");
  return data;
};
