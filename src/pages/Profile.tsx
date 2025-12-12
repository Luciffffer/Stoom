import { useParams } from 'react-router';
import { useQuery } from '@tanstack/react-query';
import { userQueries } from '@/api/queries/user.ts';

import { ProfileSection } from '@/components/layout/profile/profile-section.tsx';
import { ProfileAchievementsSection } from '@/components/layout/profile/profile-achievements-section.tsx';
import { toast } from 'sonner';
import { ProfileBanner } from '@/components/layout/profile/profile-banner.tsx';
import { ProfileHeader } from '@/components/layout/profile/profile-header.tsx';
import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';

export default function Profile() {
  const { id } = useParams();

  const { data: user, isLoading, isError } = useQuery(userQueries.byId(id!));
  const { loggedInUser } = useContext(SecurityContext);

  if (isError) {
    toast.error('Failed to load profile. Please try again later.');
  }

  return (
    <div className="px-6 mt-9 pb-24 flex flex-col gap-12 *:w-full">
      <ProfileBanner
        bannerUrl={user?.profile?.bannerUrl}
        shouldShowSkeleton={isLoading}
      />
      <div className="mx-auto max-w-6xl -mb-3 relative flex flex-col gap-20 ">
        <ProfileHeader
          user={user}
          loggedInUser={loggedInUser}
          shouldShowSkeleton={isLoading}
        />
        <ProfileSection title={'Favourite games'}></ProfileSection>
        <ProfileAchievementsSection user={user} isLoading={isLoading} />
      </div>
    </div>
  );
}
