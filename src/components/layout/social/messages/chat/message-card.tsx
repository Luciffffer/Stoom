import type { Message } from '@/model/chat/message.ts';
import { Avatar, AvatarFallback } from '@/components/ui/avatar.tsx';
import { AvatarImage } from '@radix-ui/react-avatar';
import { formatMessageTime } from '@/lib/chat-helpers.ts';
import type { ChatUser } from '@/model/chat/ChatUser.ts';

interface MessageCardProps {
  user: ChatUser;
  messages: Message[];
}

export function MessageCard({ user, messages }: MessageCardProps) {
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
