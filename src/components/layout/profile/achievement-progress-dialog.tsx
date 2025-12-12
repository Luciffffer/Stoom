import { useMemo } from 'react';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import { Progress } from '@/components/ui/progress';
import AchievementCard from '@/components/layout/game/achievement-card';
import type { Game } from '@/model/game';

interface AchievementProgressDialogProps {
  game: Game;
  unlockedAchievementIds: string[];
  children: React.ReactNode;
}

export function AchievementProgressDialog({
  game,
  unlockedAchievementIds,
  children,
}: AchievementProgressDialogProps) {
  const totalAchievements = game.achievements.length;
  const unlockedCount = game.achievements.filter(a =>
    unlockedAchievementIds.includes(a.id)
  ).length;

  // Sort achievements: unlocked first, then locked
  const sortedAchievements = useMemo(() => {
    return [...game.achievements].sort((a, b) => {
      const aUnlocked = unlockedAchievementIds.includes(a.id);
      const bUnlocked = unlockedAchievementIds.includes(b.id);
      if (aUnlocked === bUnlocked) return 0;
      return aUnlocked ? -1 : 1;
    });
  }, [game.achievements, unlockedAchievementIds]);

  return (
    <Dialog>
      <DialogTrigger asChild>{children}</DialogTrigger>
      <DialogContent className="max-w-lg max-h-[80vh] flex flex-col">
        <DialogHeader className="text-center">
          <DialogTitle className="text-2xl text-center">
            {game.gameSpecs.title}
          </DialogTitle>
          <div className="relative mt-2">
            <Progress
              value={unlockedCount}
              max={totalAchievements}
              className="h-4"
            />
            <span className="absolute inset-0 flex items-center justify-center text-xs font-medium text-primary-foreground">
              {unlockedCount}/{totalAchievements}
            </span>
          </div>
        </DialogHeader>

        <ul className="flex flex-col gap-3 overflow-y-auto pr-2 [&::-webkit-scrollbar]:w-2 [&::-webkit-scrollbar-track]:bg-transparent [&::-webkit-scrollbar-thumb]:bg-muted [&::-webkit-scrollbar-thumb]:rounded-full">
          {sortedAchievements.map(achievement => (
            <AchievementCard
              key={achievement.id}
              achievement={achievement}
              isUnlocked={unlockedAchievementIds.includes(achievement.id)}
            />
          ))}
        </ul>
      </DialogContent>
    </Dialog>
  );
}
