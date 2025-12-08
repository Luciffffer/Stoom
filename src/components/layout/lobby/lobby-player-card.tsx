import { Avatar, AvatarFallback, AvatarImage } from '@radix-ui/react-avatar';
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
      <Avatar className=" rounded-md overflow-hidden">
        <AvatarImage
          src={imageUrl}
          className="aspect-square max-w-24 object-cover"
        />
        <AvatarFallback>{name.at(0)}</AvatarFallback>
      </Avatar>
      <p className="text-primary-foreground text-2xl max-w-[120px] text-center break-words">
        {name}
      </p>
      <Badge variant={ready ? 'default' : 'secondary'}>
        {ready ? <Check /> : <X />}
        {ready ? 'Ready' : 'Not ready'}
      </Badge>
    </div>
  );
}
