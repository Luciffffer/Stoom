import type { User } from '@/model/user.ts';
import {
  Avatar,
  AvatarFallback,
  AvatarImage,
} from '@/components/ui/avatar.tsx';
import { Button } from '@/components/ui/button.tsx';
import { Skeleton } from '@/components/ui/skeleton.tsx';
import { Pencil, Wallpaper } from 'lucide-react';

interface ProfileHeaderProps {
  loggedInUser?: User;
  shouldShowSkeleton: boolean;
  avatarPreviewUrl?: string | null;
  onAvatarChange?: (file: File) => void;
  onBannerChange?: (file: File) => void;
  marginTopDisabled?: boolean;
}

export function SettingsHeader({
  loggedInUser,
  shouldShowSkeleton,
  avatarPreviewUrl,
  onAvatarChange,
  onBannerChange,
  marginTopDisabled = false,
}: ProfileHeaderProps) {
  function handleAvatarChange(e: React.ChangeEvent<HTMLInputElement>) {
    const avatarFile = e.target.files?.[0];
    if (avatarFile && onAvatarChange) onAvatarChange(avatarFile);
  }

  function handleBannerChange(e: React.ChangeEvent<HTMLInputElement>) {
    const bannerFile = e.target.files?.[0];
    if (bannerFile && onBannerChange) onBannerChange(bannerFile);
  }

  // Optional: show toast, refetch user, etc.

  if (shouldShowSkeleton) {
    return (
      <div className={`w-full ${marginTopDisabled ? '' : 'mt-[125px]'}`}>
        <div className="flex justify-between items-center mb-10">
          <div className="flex items-center gap-6">
            <Skeleton className="w-30 h-30 rounded-full bg-muted" />
            <div className="space-y-2">
              <Skeleton className="h-6 w-40 bg-muted rounded" />
              <Skeleton className="h-4 w-28 bg-muted rounded" />
            </div>
          </div>
          <div className="flex items-center gap-3">
            <Skeleton className="h-10 w-24 rounded-md bg-muted" />
            <Skeleton className="h-10 w-24 rounded-md bg-muted" />
          </div>
        </div>
        <Skeleton className="max-w-[800px] h-4 mt-2 bg-muted rounded" />
        <Skeleton className="max-w-[625px] h-4 mt-2 bg-muted rounded" />
        <Skeleton className="max-w-[550px] h-4 mt-2 bg-muted rounded" />
      </div>
    );
  }

  return (
    <div className="w-full mt-[125px]">
      <div className="flex justify-between items-center mb-10">
        <div className="flex items-center gap-6">
          <div className="relative">
            <label
              htmlFor="avatar-upload"
              className="cursor-pointer relative inline-block group"
            >
              <Avatar className="w-30 h-30 transition group-hover:opacity-80">
                <AvatarImage
                  src={avatarPreviewUrl ?? loggedInUser?.profile?.avatarUrl}
                  alt={`${loggedInUser?.username} avatar`}
                />
                <AvatarFallback className="text-4xl">
                  {loggedInUser?.username?.[0]}
                </AvatarFallback>
              </Avatar>

              {/* Edit Icon Overlay */}
              <div className="absolute inset-0 flex items-center justify-center">
                <div className="bg-black/60 text-white p-1.5 rounded-full opacity-0 group-hover:opacity-100 transition">
                  <Pencil size={16} />
                </div>
              </div>
            </label>

            <input
              id="avatar-upload"
              type="file"
              accept="image/*"
              className="hidden"
              onChange={handleAvatarChange}
            />
          </div>

          <div>
            <h2 className="text-3xl font-medium mb-1">
              {' '}
              {loggedInUser?.firstName} {loggedInUser?.lastName}
            </h2>
            <h5 className="text-sm text-muted-foreground">
              @{loggedInUser?.username}
            </h5>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <>
            <div className="relative">
              <Button
                variant="outline"
                onClick={() =>
                  document.getElementById('banner-upload')?.click()
                }
              >
                <Wallpaper />
                Change banner
              </Button>
              <input
                id="banner-upload"
                type="file"
                accept="image/*"
                className="hidden"
                onChange={handleBannerChange}
              />
            </div>
          </>
        </div>
      </div>
      <div className="max-w-[800px]">
        <p className="text-muted-foreground">{loggedInUser?.profile?.bio}</p>
      </div>
    </div>
  );
}
