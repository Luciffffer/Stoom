import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import type { Achievement } from '@/model/achievement';
import { useState } from 'react';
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

  return (
    <div className="mt-6">
      <h2 className="font-medium text-muted-foreground">Achievements</h2>
      <ul className="flex flex-col gap-3 mt-3">
        {!achievements &&
          Array.from({ length: 3 }).map((_, index) => (
            <Skeleton key={index} className="h-24 w-full rounded-lg" />
          ))}

        {achievements?.slice(0, visibleCount).map(achievement => (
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
