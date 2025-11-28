import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import type { Achievement } from '@/model/achievement';
import { useState } from 'react';

interface AchievementsListProps {
  achievements: Achievement[] | null;
}

function AchievementsList({ achievements }: AchievementsListProps) {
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

  return (
    <div className="mt-6">
      <h2 className="font-medium text-muted-foreground">Achievements</h2>
      <ul className="flex flex-col gap-3 mt-3">
        {!achievements &&
          Array.from({ length: 3 }).map((_, index) => (
            <Skeleton key={index} className="h-24 w-full rounded-lg" />
          ))}

        {achievements?.slice(0, visibleCount).map(achievement => (
          <li
            key={achievement.id}
            className="text-card-foreground bg-accent/70 flex items-center p-3 rounded-lg gap-3"
          >
            <img
              src={achievement.iconUrl}
              alt={achievement.name}
              className="w-14 h-14"
            />
            <div>
              <h3 className="font-semibold">{achievement.name}</h3>
              <p className="text-sm text-muted-foreground mt-1">
                {achievement.description}
              </p>
            </div>
          </li>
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
