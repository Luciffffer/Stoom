import { useEffect, useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import type { AxiosError } from 'axios';
import type { User } from '@/model/user.ts';
import { userKeys } from '@/api/keys/user.ts';

interface FileUploadOptions {
  userId: string;
  initialUrl: string | null;
  uploadFn: (file: File) => Promise<User>;
  selectUrl: (user: User) => string | null;
}

export function useProfileImageUpload({
  userId,
  initialUrl,
  uploadFn,
  selectUrl,
}: FileUploadOptions) {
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
    mutate: uploadMutation,
    isPending,
    isError,
    error,
  } = useMutation<User, AxiosError, File>({
    mutationFn: uploadFn,
    onSuccess: updatedUser => {
      queryClient.setQueryData(userKeys.byId(userId), updatedUser);

      // Update local preview for immediate UI feedback
      setPreview(selectUrl(updatedUser));
      setFile(null);
    },
  });

  function handleChange(newFile: File) {
    setFile(newFile);
    setPreview(URL.createObjectURL(newFile));
  }

  function upload() {
    if (file) uploadMutation(file);
  }

  return {
    file,
    preview,
    handleChange,
    upload,
    isUploading: isPending,
    isUploadError: isError,
    uploadError: error,
  };
}
