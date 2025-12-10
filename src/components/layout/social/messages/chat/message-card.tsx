import type { Message } from '@/model/chat/message.ts';
import { Avatar, AvatarFallback } from '@/components/ui/avatar.tsx';
import { AvatarImage } from '@radix-ui/react-avatar';
import { formatMessageTime } from '@/lib/chat-helpers.ts';
import type { ChatUser } from '@/model/chat/ChatUser.ts';
import { Skeleton } from '@/components/ui/skeleton.tsx';
import { useState } from 'react';

interface MessageCardProps {
  user: ChatUser;
  messages: Message[];
  shouldShowSkeleton?: boolean;
}

const getRandomInt = (min: number, max: number) =>
  Math.floor(Math.random() * (max - min + 1) + min);
const widths = ['w-32', 'w-48', 'w-56', 'w-64', 'w-40', 'w-52'];

export function MessageCard({
  user,
  messages,
  shouldShowSkeleton,
}: MessageCardProps) {
  const [randomData] = useState(() => {
    if (!shouldShowSkeleton) return null;

    const randomMessageCount = getRandomInt(1, 4);
    const lines = Array.from({ length: randomMessageCount }).map(() => ({
      widthClass: widths[getRandomInt(0, widths.length - 1)],
    }));
    return { lines };
  });

  if (shouldShowSkeleton) {
    const messageLines = randomData?.lines || [];
    return (
      <div className="flex gap-2">
        <Skeleton className="w-8 h-8 rounded-full bg-muted" />
        <div className="flex flex-col gap-1">
          <div className="flex items-center gap-2 mb-1">
            <Skeleton className="h-4 w-20 bg-muted rounded" />
            <Skeleton className="h-3 w-16 bg-muted rounded" />
          </div>
          {/* Render lines using the stable, pre-calculated data */}
          {messageLines.map((line, index) => (
            <Skeleton
              key={index}
              className={`h-4 bg-muted rounded ${line.widthClass}`}
            />
          ))}
        </div>
      </div>
    );
  }

  if (messages.length === 0) {
    return null;
  }

  return (
    <div className="flex gap-2">
      <Avatar className="w-8 h-8">
        <AvatarImage src={user.avatarUrl} alt={`${user.avatarUrl} avatar`} />
        <AvatarFallback>{user.username?.[0]}</AvatarFallback>
      </Avatar>
      <div>
        <div className="flex items-center gap-1">
          <h5 className="text-foreground font-medium text-sm group-hover/header:text-foreground  transition-all duration-300 ease-in-out">
            {user.username}
          </h5>
          <span className="text-muted-foreground text-xs font-medium">
            {formatMessageTime(messages[0].sentAt)}
          </span>
        </div>
        <div>
          {messages.map(message => (
            <p
              key={message.id}
              className="text-sm text-muted-foreground font-extralight mb-1"
            >
              {message.content}
            </p>
          ))}
        </div>
      </div>
    </div>
  );
}
