import { ChatCard } from '@/components/layout/social/messages/overview/chat-card.tsx';
import type { ChatUser } from '@/model/chat/ChatUser.ts';
import type { Friend } from '@/model/friend.ts';
import { useSendMessage } from '@/hooks/chat/use-send-message.ts';

interface ChatNewListProps {
  friends?: Friend[];
  shouldShowSkeleton?: boolean;
}

export function ChatNewList({ friends, shouldShowSkeleton }: ChatNewListProps) {
  const { handleSendMessage } = useSendMessage();
  const skeletons = Array.from({ length: 8 }).map((_, index) => (
    <ChatCard key={index} shouldShowSkeleton={true} onClick={() => {}} />
  ));
  if (shouldShowSkeleton) {
    return <div className="flex flex-col gap-1">{skeletons}</div>;
  }

  return (
    <div className="flex flex-col gap-1">
      {friends && friends.length > 0 ? (
        friends.map(friend => {
          const chatUser: ChatUser = {
            id: friend.userId,
            username: friend.username,
            avatarUrl: friend.avatarUrl,
            avatarFrameUrl: friend.avatarFrameUrl,
          };

          return (
            <ChatCard
              key={chatUser.id}
              user={[chatUser]}
              onClick={() => handleSendMessage(chatUser.id)}
            />
          );
        })
      ) : (
        <p className="text-sm text-muted-foreground">No friends found.</p>
      )}
    </div>
  );
}
