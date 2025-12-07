import { useQuery } from '@tanstack/react-query';
import { userQueries } from '@/api/queries/user.ts';

import { ProfileSection } from '@/components/layout/profile/profile-section.tsx';
import { toast } from 'sonner';
import { ProfileBanner } from '@/components/layout/profile/profile-banner.tsx';
import { useContext, useState } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { SettingsHeader } from '@/components/layout/settings/settings-header.tsx';
import { RippleButton } from '@/components/ui/ripple-button.tsx';

export default function Settings() {
  const { loggedInUser } = useContext(SecurityContext);
  const userId = loggedInUser?.id;

  const {
    data: user,
    isLoading,
    isError,
  } = useQuery({
    ...userQueries.byId(userId ?? ''), // fallback value
    enabled: !!userId, // only run when userId exists
  });

  const isUserLoading = !loggedInUser || isLoading;

  const [avatarFile, setAvatarFile] = useState<File | null>(null);
  const [avatarPreview, setAvatarPreview] = useState<string | null>(null);

  function handleAvatarChange(file: File) {
    setAvatarFile(file);
    setAvatarPreview(URL.createObjectURL(file));
  }

  async function handleSaveSettings() {
    if (avatarFile) {
      const formData = new FormData();
      formData.append('avatar', avatarFile);
      await fetch('/api/users/me/avatar', { method: 'POST', body: formData });
    }
  }

  if (isError) {
    toast.error('Failed to load profile. Please try again later.');
  }

  return (
    <div className="px-6 mt-9 pb-24 flex flex-col gap-12 *:w-full">
      <ProfileBanner
        bannerUrl={user?.profile?.bannerUrl}
        shouldShowSkeleton={isUserLoading}
      />
      <div className="mx-auto max-w-6xl -mb-3 relative flex flex-col gap-20 ">
        <SettingsHeader
          loggedInUser={loggedInUser}
          shouldShowSkeleton={isUserLoading}
          previewUrl={avatarPreview}
          onAvatarChange={handleAvatarChange}
        />

        <ProfileSection title={'Profile settings'}>
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 pt-6">
            <div className="grid w-full items-center gap-3">
              <Label htmlFor="firstName">First name</Label>
              <Input type="text" id="firstName" placeholder="First name" />
            </div>

            <div className="grid w-full items-center gap-3">
              <Label htmlFor="lastName">Last name</Label>
              <Input type="text" id="lastName" placeholder="Last name" />
            </div>
            <div className="grid w-full items-center gap-3">
              <Label htmlFor="firstName">Email</Label>
              <Input type="text" id="firstName" placeholder="First name" />
            </div>

            <div className="grid w-full items-center gap-3">
              <Label htmlFor="lastName">Last name</Label>
              <Input type="text" id="lastName" placeholder="Last name" />
            </div>

            {/* Third field spans the whole row on large screens */}
            <div className="grid w-full lg:col-span-2 items-center gap-3">
              <Label htmlFor="email">Email</Label>
              <Input type="text" id="email" placeholder="Email" />
            </div>
          </div>
        </ProfileSection>

        <div className="flex flex-wrap items-right justify-end gap-8 py-8">
          <RippleButton variant="default" onClick={handleSaveSettings}>
            Save settings
          </RippleButton>
        </div>
      </div>
    </div>
  );
}
