import { useMutation, useQueryClient } from '@tanstack/react-query';
import type { UserSettingsData } from '@/model/user.ts';
import { patchUserSettings } from '@/services/profile/profileService.ts';
import { userKeys } from '@/api/keys/user.ts';

export function useUpdateProfile(id: string) {
  const queryClient = useQueryClient();
  const {
    mutate: updateProfile,
    isPending,
    isError,
    error,
  } = useMutation({
    mutationKey: ['updateUserSettings', id],
    mutationFn: (data: UserSettingsData) => patchUserSettings(data),
    onSuccess: updatedUser => {
      // Directly update the cache for this user
      queryClient.setQueryData(userKeys.byId(id), updatedUser);
    },
  });
  return {
    updateProfile,
    isPending,
    isError,
    error,
  };
}
