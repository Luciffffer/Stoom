import { Avatar, AvatarFallback } from '@/components/ui/avatar.tsx';
import { AvatarImage } from '@radix-ui/react-avatar';
import type { ChatUser } from '@/model/chat/ChatUser.ts';
import type { ConversationType } from '@/model/chat/conversation.ts';
import UserAvatar from '@/components/layout/user-avatar.tsx';

interface ChatAvatarProps {
  otherParticipants: ChatUser[];
  loggedInUser?: ChatUser;
  conversationType?: ConversationType;
  avatarSize?: 'xs' | 'sm' | 'md' | 'lg';
}

export function ChatAvatar({
  otherParticipants,
  loggedInUser,
  conversationType,
  avatarSize = 'xs',
}: ChatAvatarProps) {
  if (otherParticipants.length === 0 && conversationType != 'AIBOT')
    return null;

  const isDirect = conversationType === 'DIRECT';
  const isGroup = conversationType === 'GROUP';
  const isAiBot = conversationType === 'AIBOT';

  const firstParticipant = otherParticipants[0];
  const secondParticipant = otherParticipants[1];

  return (
    <div className={`relative ${isGroup ? 'w-8 h-8 m-2' : ''}`}>
      {isAiBot && (
        <Avatar className="w-8 h-8">
          <AvatarImage src="/img/chatbot-avatar.png" alt="ai chatbot avatar" />
          <AvatarFallback>ai</AvatarFallback>
        </Avatar>
      )}

      {/* Direct message */}
      {isDirect && (
        <UserAvatar
          username={firstParticipant?.username}
          avatarFrameUrl={firstParticipant?.avatarFrameUrl}
          avatarUrl={firstParticipant?.avatarUrl}
          size={avatarSize}
        />
      )}

      {/* Group chat with 2 or more other participants */}
      {isGroup && otherParticipants.length >= 2 && (
        <>
          <Avatar className="w-6 h-6 absolute -top-0.5 -left-0.5 outline-3 outline-sidebar rounded-full">
            <AvatarImage
              src={firstParticipant.avatarUrl}
              alt={`${firstParticipant.username} avatar`}
            />
            <AvatarFallback>{firstParticipant.username?.[0]}</AvatarFallback>
          </Avatar>
          <Avatar className="w-6 h-6 absolute -bottom-0.5 -right-0.5 outline-3 outline-sidebar rounded-full">
            <AvatarImage
              src={secondParticipant.avatarUrl}
              alt={`${secondParticipant.username} avatar`}
            />
            <AvatarFallback>{secondParticipant.username?.[0]}</AvatarFallback>
          </Avatar>
        </>
      )}

      {/* Group chat with only 1 other participant */}
      {isGroup && otherParticipants.length === 1 && loggedInUser && (
        <>
          <Avatar className="w-6 h-6 absolute -top-0.5 -left-0.5 outline-3 outline-sidebar rounded-full">
            <AvatarImage
              src={firstParticipant.avatarUrl}
              alt={`${firstParticipant.username} avatar`}
            />
            <AvatarFallback>{firstParticipant.username?.[0]}</AvatarFallback>
          </Avatar>
          <Avatar className="w-6 h-6 absolute -bottom-0.5 -right-0.5 outline-3 outline-sidebar rounded-full">
            <AvatarImage src={loggedInUser.avatarUrl} alt={`You avatar`} />
            <AvatarFallback>{loggedInUser.username?.[0]}</AvatarFallback>
          </Avatar>
        </>
      )}
    </div>
  );
}
