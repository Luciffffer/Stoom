import { useQuery } from '@tanstack/react-query';
import { useMemo, useContext } from 'react';
import { achievementQueries } from '@/api/queries/achievement';
import { gameQueries } from '@/api/queries/game';
import AchievementCard from '@/components/layout/game/achievement-card';
import { AchievementProgressDialog } from '@/components/layout/profile/achievement-progress-dialog';
import { Skeleton } from '@/components/ui/skeleton';
import SecurityContext from '@/context/security/security-context';
import type { User } from '@/model/user';
import type { Achievement } from '@/model/achievement';
import type { Game } from '@/model/game';
import EmptyStateMessage from '@/components/layout/empty-state-message.tsx';
import { Trophy } from 'lucide-react';

interface ProfileAchievementsSectionProps {
  user: User | undefined;
  isLoading: boolean;
}

interface GameAchievementGroup {
  game: Game;
  unlockedAchievements: Achievement[];
  unlockedAchievementIds: string[];
}

export function ProfileAchievementsSection({
  user,
  isLoading: isUserLoading,
}: ProfileAchievementsSectionProps) {
  const { loggedInUser } = useContext(SecurityContext);

  const isOwnProfile = loggedInUser?.id === user?.id;
  const visibility = user?.profile?.achievementsVisibility ?? 'PUBLIC';

  // Visibility logic: PUBLIC and FRIENDS show, PRIVATE only shows on own profile
  const shouldShowAchievements =
    visibility === 'PUBLIC' ||
    visibility === 'FRIENDS' ||
    (visibility === 'PRIVATE' && isOwnProfile);

  const { data: userAchievements, isLoading: isLoadingAchievements } = useQuery(
    {
      ...achievementQueries.byUserId(user?.id ?? ''),
      enabled: !!user?.id && shouldShowAchievements,
    }
  );

  const { data: games, isLoading: isLoadingGames } = useQuery({
    ...gameQueries.all(),
    enabled: shouldShowAchievements,
  });

  // Group achievements by game
  const achievementGroups = useMemo((): GameAchievementGroup[] => {
    if (!userAchievements || !games) return [];

    const groupMap = new Map<string, GameAchievementGroup>();

    for (const ua of userAchievements) {
      const game = games.find(g => g.id === ua.gameId);
      if (!game) continue;

      if (!groupMap.has(ua.gameId)) {
        groupMap.set(ua.gameId, {
          game,
          unlockedAchievements: [],
          unlockedAchievementIds: [],
        });
      }

      const achievement = game.achievements.find(
        a => a.id === ua.achievementId
      );
      if (achievement) {
        const group = groupMap.get(ua.gameId)!;
        group.unlockedAchievements.push(achievement);
        group.unlockedAchievementIds.push(achievement.id);
      }
    }

    return Array.from(groupMap.values());
  }, [userAchievements, games]);

  const isLoading = isUserLoading || isLoadingAchievements || isLoadingGames;

  if (!shouldShowAchievements) {
    return (
      <section>
        <h2 className="text-2xl text-accent-foreground mb-3">Achievements</h2>
        <p className="text-muted-foreground">
          This user's achievements are private.
        </p>
      </section>
    );
  }

  if (isLoading) {
    return (
      <section>
        <h2 className="text-2xl text-accent-foreground mb-3">Achievements</h2>
        <div className="flex flex-col gap-6">
          <div>
            <Skeleton className="h-6 w-32 mb-3" />
            <div className="flex flex-wrap gap-3">
              {Array.from({ length: 3 }).map((_, i) => (
                <Skeleton key={i} className="h-20 w-56 rounded-lg" />
              ))}
            </div>
          </div>
        </div>
      </section>
    );
  }

  if (achievementGroups.length === 0) {
    return (
      <section>
        <h2 className="text-2xl text-accent-foreground mb-3">Achievements</h2>
        <EmptyStateMessage icon={Trophy} title="No achievements Found" />
      </section>
    );
  }

  return (
    <section>
      <h2 className="text-2xl text-accent-foreground mb-3">Achievements</h2>
      <div className="flex flex-col gap-6">
        {achievementGroups.map(group => (
          <div key={group.game.id}>
            <AchievementProgressDialog
              game={group.game}
              unlockedAchievementIds={group.unlockedAchievementIds}
            >
              <h3 className="text-xl text-muted-foreground mb-3 cursor-pointer hover:text-foreground transition-colors">
                {group.game.gameSpecs.title}
              </h3>
            </AchievementProgressDialog>
            <ul className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3">
              {group.unlockedAchievements.map(achievement => (
                <AchievementCard
                  key={achievement.id}
                  achievement={achievement}
                  isUnlocked={true}
                />
              ))}
            </ul>
          </div>
        ))}
      </div>
    </section>
  );
}
