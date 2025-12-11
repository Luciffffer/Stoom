import type { Achievement } from '@/model/achievement';
import { cn } from '@/lib/utils';

interface AchievementCardProps {
    achievement: Achievement;
    isUnlocked?: boolean;
}

function AchievementCard({
    achievement,
    isUnlocked = true,
}: AchievementCardProps) {
    return (
        <li className={cn('text-card-foreground bg-accent/70 flex items-center p-3 rounded-lg gap-3', !isUnlocked && 'opacity-60')}>
            <img
                src={achievement.iconUrl}
                alt={achievement.name}
                className={cn('w-14 h-14', !isUnlocked && 'grayscale opacity-50')}
            />
            <div className={cn(!isUnlocked && 'opacity-80')}>
                <h3 className="font-semibold">{achievement.name}</h3>
                <p className="text-sm text-muted-foreground mt-1">
                    {achievement.description}
                </p>
            </div>
        </li>
    );
}

export default AchievementCard;
