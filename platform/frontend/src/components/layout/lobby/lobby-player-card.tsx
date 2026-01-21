import { Badge } from '@/components/ui/badge';
import { Check, X } from 'lucide-react';
import UserAvatar from '@/components/layout/user-avatar.tsx';

interface LobbyPlayerCardProps {
  imageUrl?: string;
  avatarFrameUrl?: string;
  name: string;
  ready: boolean;
}

export function LobbyPlayerCard({
  imageUrl,
  avatarFrameUrl,
  name,
  ready,
}: LobbyPlayerCardProps) {
  return (
    <div className="flex flex-col items-center justify-center rounded-md bg-black/30 p-9 gap-6 h-68 w-44">
      <UserAvatar
        username={name}
        avatarFrameUrl={avatarFrameUrl}
        avatarUrl={imageUrl}
        size="custom"
        customSize={110}
      />

      <p className="text-primary-foreground text-lg max-w-[120px] text-center truncate">
        {name}
      </p>

      <Badge variant={ready ? 'default' : 'secondary'}>
        {ready ? <Check /> : <X />}
        {ready ? 'Ready' : 'Not ready'}
      </Badge>
    </div>
  );
}
