import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import type { Achievement } from '@/model/achievement';
import { useMemo, useState } from 'react';
import AchievementCard from './achievement-card';

interface AchievementsListProps {
  achievements: Achievement[] | null;
  unlockedAchievementIds?: string[];
}

function AchievementsList({ achievements, unlockedAchievementIds }: AchievementsListProps) {
  const [visibleCount, setVisibleCount] = useState(3);
  const [isAllVisible, setIsAllVisible] = useState(false);

  const increaseVisibleCount = () => {
    if (!achievements) return;

    if (visibleCount >= achievements.length) {
      setIsAllVisible(true);
      return;
    }
    setVisibleCount(prevCount => prevCount + 3);
  };

  const isUnlocked = (achievementId: string) => {
    if (!unlockedAchievementIds) return true;
    return unlockedAchievementIds.includes(achievementId);
  };

  const sortedAchievements = useMemo(() => {
    if (!achievements) return null;
    return [...achievements].sort((a, b) => {
      const aUnlocked = !unlockedAchievementIds || unlockedAchievementIds.includes(a.id);
      const bUnlocked = !unlockedAchievementIds || unlockedAchievementIds.includes(b.id);
      if (aUnlocked === bUnlocked) return 0;
      return aUnlocked ? -1 : 1;
    });
  }, [achievements, unlockedAchievementIds]);

  return (
    <div className="mt-6">
      <h2 className="font-medium text-muted-foreground">Achievements</h2>
      <ul className="flex flex-col gap-3 mt-3">
        {!sortedAchievements &&
          Array.from({ length: 3 }).map((_, index) => (
            <Skeleton key={index} className="h-24 w-full rounded-lg" />
          ))}

        {sortedAchievements?.slice(0, visibleCount).map(achievement => (
          <AchievementCard
            key={achievement.id}
            achievement={achievement}
            isUnlocked={isUnlocked(achievement.id)}
          />
        ))}

        {!isAllVisible &&
          achievements &&
          visibleCount < achievements.length && (
            <Button
              variant="link"
              onClick={increaseVisibleCount}
              className="text-muted-foreground"
            >
              Show More
            </Button>
          )}
      </ul>
    </div>
  );
}

export default AchievementsList;
