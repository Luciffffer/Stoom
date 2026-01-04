import { useQuery } from '@tanstack/react-query';
import { userQueries } from '@/api/queries/user.ts';

import { toast } from 'sonner';
import { ProfileBanner } from '@/components/layout/profile/profile-banner.tsx';
import { useContext, useRef } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { SettingsHeader } from '@/components/layout/settings/settings-header.tsx';
import { RippleButton } from '@/components/ui/ripple-button.tsx';
import {
  uploadUserAvatar,
  uploadUserBanner,
} from '@/services/profile/profileService.ts';
import type { User, UserSettingsData } from '@/model/user.ts';
import { useProfileImageUpload } from '@/hooks/profile/use-profile-image-upload.ts';
import { SettingsForm } from '@/components/layout/settings/settings-form.tsx';
import { useUpdateProfile } from '@/hooks/profile/use-profile.ts';

interface SettingsProps {
  marginTopDisabled?: boolean;
}

export default function Settings({ marginTopDisabled = false }: SettingsProps) {
  const { loggedInUser } = useContext(SecurityContext);
  const userId = loggedInUser?.id;

  const { changePassword } = useContext(SecurityContext);

  const {
    data: user,
    isLoading,
    isError,
  } = useQuery({
    ...userQueries.byId(userId ?? ''), // fallback value
    enabled: !!userId, // only run when userId exists
  });

  const {
    preview: avatarPreview,
    handleChange: handleAvatarChange,
    upload: uploadAvatar,
    isUploadError: isUploadAvatarError,
    uploadError: uploadError,
    file: avatarFile,
  } = useProfileImageUpload({
    userId: user?.id ?? '',
    initialUrl: user?.profile?.avatarUrl ?? '',
    uploadFn: uploadUserAvatar,
    selectUrl: (u: User) => u.profile?.avatarUrl ?? null,
  });

  const {
    preview: bannerPreview,
    handleChange: handleBannerChange,
    upload: uploadBanner,
    isUploadError: isUploadBannerError,
    uploadError: uploadBannerError,
    file: bannerFile,
  } = useProfileImageUpload({
    userId: user?.id ?? '',
    initialUrl: user?.profile?.bannerUrl ?? '',
    uploadFn: uploadUserBanner,
    selectUrl: (u: User) => u.profile?.bannerUrl ?? null,
  });

  const {
    updateProfile,
    isError: isUpdateProfileError,
    error: updateProfileError,
  } = useUpdateProfile(userId ?? '');

  const isUserLoading = !loggedInUser || isLoading;

  // Reference to the form inside the drawer in FloorForm
  const formRef = useRef<HTMLFormElement>(null);

  const handleFormSubmit = async (data: UserSettingsData) => {
    const hasUserDataChanged =
      user?.username !== data.username ||
      user?.firstName !== data.firstName ||
      user?.lastName !== data.lastName ||
      user?.email !== data.email ||
      user?.profile?.favouritesVisibility !== data.favouritesVisibility ||
      user?.profile?.achievementsVisibility !== data.achievementsVisibility ||
      user?.inAppNotificationsEnabled !== data.inAppNotificationsEnabled ||
      user?.emailNotificationsEnabled !== data.emailNotificationsEnabled;
    const hasImageChanges = avatarFile || bannerFile;

    if (!hasUserDataChanged && !hasImageChanges) {
      toast.info('No changes to save.');
      return;
    }

    // Upload images if present
    if (avatarFile) uploadAvatar();
    if (bannerFile) uploadBanner();

    // Update profile only if user data changed
    if (hasUserDataChanged) {
      updateProfile(data, {
        onSuccess: () => {
          toast.success('Profile updated successfully!');
        },
      });
    }
  };

  if (isError) {
    toast.error('Failed to load profile. Please try again later.');
  }

  if (isUploadAvatarError) {
    toast.error(`Failed to upload avatar: ${uploadError?.message}`);
  }

  if (isUploadBannerError) {
    toast.error(`Failed to upload banner: ${uploadBannerError?.message}`);
  }

  if (isUpdateProfileError) {
    toast.error(
      updateProfileError?.message ||
        'Failed to update profile. Please try again later.'
    );
  }

  return (
    <div className={`px-6 pb-24 flex flex-col gap-12 *:w-full mt-9`}>
      <ProfileBanner
        bannerUrl={bannerPreview ?? ''}
        shouldShowSkeleton={isUserLoading}
      />

      <div className="mx-auto max-w-6xl -mb-3 relative flex flex-col gap-20">
        <SettingsHeader
          loggedInUser={loggedInUser}
          shouldShowSkeleton={isUserLoading}
          avatarPreviewUrl={avatarPreview}
          onAvatarChange={handleAvatarChange}
          onBannerChange={handleBannerChange}
          marginTopDisabled={marginTopDisabled}
        />

        <SettingsForm
          onSubmit={handleFormSubmit}
          user={user!}
          formRef={formRef}
        />

        <div className="flex flex-wrap items-right justify-end gap-8 py-8">
          <RippleButton variant="outline" onClick={() => changePassword()}>
            Change password
          </RippleButton>

          <RippleButton
            variant="default"
            onClick={() => formRef.current?.requestSubmit()}
          >
            Save settings
          </RippleButton>
        </div>
      </div>
    </div>
  );
}
