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
import FavouriteGameList from '@/components/layout/games/favourite-game-list.tsx';
import { useFavouriteGames } from '@/hooks/favourite/use-favourite.ts';
import ProfileStatisticsSection from '@/components/layout/profile/profile-statistics-section.tsx';

export default function Profile() {
  const { id } = useParams();
  const { isInitialised, loggedInUser, isAuthenticated } =
    useContext(SecurityContext);

  // Fetch user profile
  const { data: user, isLoading, isError } = useQuery(userQueries.byId(id!));
  if (isError) {
    toast.error('Failed to load profile. Please try again later.');
  }

  // Fetch favourite games
  const {
    games: favouriteGames,
    isLoading: isLoadingFavourites,
    isError: isErrorFavourites,
    isPrivate: isPrivateFavourites,
  } = useFavouriteGames(id, isAuthenticated());

  // Only show toast for "real" errors (not private)
  if (isErrorFavourites && !isPrivateFavourites) {
    toast.error('Failed to load favourite games. Please try again later.');
  }

  return (
    <div className="px-6 mt-9 pb-24 flex flex-col gap-12 *:w-full">
      <ProfileBanner
        bannerUrl={user?.profile?.bannerUrl}
        shouldShowSkeleton={isLoading}
      />

      <div className="mx-auto max-w-6xl -mb-3 relative flex flex-col gap-20">
        <ProfileHeader
          user={user}
          loggedInUser={loggedInUser}
          shouldShowSkeleton={isLoading}
        />

        <ProfileSection title={'Favourite games'}>
          <FavouriteGameList
            games={favouriteGames ?? null}
            showTitle={false}
            isPrivate={
              isPrivateFavourites ||
              user?.profile?.favouritesVisibility === 'PRIVATE' ||
              (!isAuthenticated() &&
                user?.profile?.favouritesVisibility != 'PUBLIC')
            }
            shouldShowSkeleton={isLoadingFavourites || !isInitialised}
          />
        </ProfileSection>

        <ProfileAchievementsSection user={user} isLoading={isLoading} />
        <ProfileSection title={'Statistics'}>
          <ProfileStatisticsSection user={user} />
        </ProfileSection>
      </div>
    </div>
  );
}
