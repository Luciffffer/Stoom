import { useEffect, useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import type { AxiosError } from 'axios';
import { uploadUserAvatar } from '@/services/profile/profileService.ts';
import { userKeys } from '@/api/keys/user.ts';
import { toast } from 'sonner';
import type { User } from '@/model/user.ts';

export function useAvatarUpload(userId: string, initialUrl: string | null) {
  const queryClient = useQueryClient();
  const [preview, setPreview] = useState<string | null>(initialUrl);
  const [file, setFile] = useState<File | null>(null);

  useEffect(() => {
    if (!file && initialUrl && preview !== initialUrl) {
      // Wrap in a microtask to avoid synchronous state update warning
      Promise.resolve().then(() => setPreview(initialUrl));
    }
  }, [initialUrl, file, preview]);

  const {
    mutate: uploadAvatarMutation,
    isPending: isUploading,
    isError: isUploadError,
    error: uploadError,
  } = useMutation<User, AxiosError, File>({
    mutationFn: (file: File) => uploadUserAvatar(file),
    onSuccess: updatedUser => {
      queryClient.setQueryData(userKeys.byId(userId), updatedUser);

      // Update local preview for immediate UI feedback
      setPreview(updatedUser.profile?.avatarUrl ?? null);
      setFile(null);
    },
  });

  function handleChange(newFile: File) {
    setFile(newFile);
    setPreview(URL.createObjectURL(newFile));
  }

  function saveAvatar() {
    if (file) {
      uploadAvatarMutation(file);
    } else {
      toast.info('No changes to save');
    }
  }

  return {
    file,
    preview,
    handleChange,
    uploadAvatar: saveAvatar,
    isUploading,
    isUploadError,
    uploadError,
  };
}
