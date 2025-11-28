import api from "@/lib/api";
import { categoryKeys } from "../keys/categories";

export const categoryQueries = {
  all: () => ({
    queryKey: categoryKeys.all,
    queryFn: async (): Promise<string[]> => {
      const { data } = await api.get<string[]>('/games/categories');
      return data;
    }
  })
}