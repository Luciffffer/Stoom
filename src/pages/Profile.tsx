import { useParams } from 'react-router';
import { useQuery } from '@tanstack/react-query';
import { userQueries } from '@/api/queries/user.ts';

import { ProfileSection } from '@/components/layout/profile/profile-section.tsx';
import { toast } from 'sonner';
import { ProfileBanner } from '@/components/layout/profile/profile-banner.tsx';
import { ProfileHeader } from '@/components/layout/profile/profile-header.tsx';

export default function Profile() {
  const { id } = useParams();

  const { data: user, isLoading, isError } = useQuery(userQueries.byId(id!));

  if (isError) {
    toast.error('Failed to load profile. Please try again later.');
  }

  return (
    <div className="px-6 mt-9 pb-24 flex flex-col gap-12 *:w-full">
      <ProfileBanner bannerUrl={user?.profile?.bannerUrl} />
      <div className="mx-auto max-w-6xl -mb-3 relative flex flex-col gap-20 ">
        <ProfileHeader user={user} />
        <ProfileSection title={'Favourite games'}></ProfileSection>
        <ProfileSection title={'Achievements'} />
      </div>
    </div>
  );
}
