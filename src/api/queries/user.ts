import { userKeys } from '@/api/keys/user.ts';
import { getUserById } from '@/services/user/userService.ts';
import type { User } from '@/model/user.ts';

export const userQueries = {
  byId: (id: string) => ({
    queryKey: userKeys.byId(id),
    queryFn: async (): Promise<User> => {
      return getUserById(id as string);
    },
  }),
};
