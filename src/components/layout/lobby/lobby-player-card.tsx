import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import { Badge } from '@/components/ui/badge';
import { Check, X } from 'lucide-react';

interface LobbyPlayerCardProps {
  imageUrl?: string;
  name: string;
  ready: boolean;
}

export function LobbyPlayerCard({
  imageUrl,
  name,
  ready,
}: LobbyPlayerCardProps) {
  return (
    <div className="flex flex-col items-center justify-center rounded-md bg-black/30 p-9 gap-6 h-68 w-44">
      <Avatar className="h-24 w-24 rounded-md">
        <AvatarImage src={imageUrl} className="object-cover" />
        <AvatarFallback className="rounded-md text-4xl">
          {name.at(0)}
        </AvatarFallback>
      </Avatar>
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
