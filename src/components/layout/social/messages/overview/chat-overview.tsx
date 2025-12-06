import { ChatMenu } from '@/components/layout/social/messages/overview/chat-menu.tsx';
import { SocialPanelSection } from '@/components/layout/social/social-panel-section.tsx';
import { ChatList } from '@/components/layout/social/messages/overview/chat-list.tsx';
import { useConversations } from '@/hooks/chat/use-conversations.ts';
import { useContext, useState } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { FriendsList } from '@/components/layout/social/friends/friends/friends-list.tsx';
import { FriendRequestList } from '@/components/layout/social/friends/requests/friend-request-list.tsx';
import { ChatNewList } from '@/components/layout/social/messages/overview/chat-new-list.tsx';
import { useFriends } from '@/hooks/friends/use-friends.ts';
import { toast } from 'sonner';

interface ChatOverviewProps {
  onOpenChat: (conversationId: string) => void;
}
export function ChatOverview({ onOpenChat }: ChatOverviewProps) {
  const { conversations, isLoading, isError } = useConversations();
  const { loggedInUser } = useContext(SecurityContext);
  const [activeTab, setActiveTab] = useState<'messages' | 'new'>('messages');

  const {
    friends,
    isLoading: isLoadingFriends,
    isError: isErrorFriends,
  } = useFriends();

  if (isErrorFriends) {
    toast.error('Failed to load friends. Please try again later.');
  }

  if (conversations === undefined || loggedInUser === undefined) {
    return null;
  }

  return (
    <>
      <ChatMenu activeTab={activeTab} setActiveTab={setActiveTab} />

      {activeTab === 'messages' && (
        <SocialPanelSection title="Messages">
          <ChatList
            conversations={conversations}
            loggedInUserId={loggedInUser?.id}
            onChatClick={onOpenChat}
          />
        </SocialPanelSection>
      )}
      {activeTab === 'new' && (
        <SocialPanelSection title="New message">
          <ChatNewList friends={friends} onOpenNewConversation={onOpenChat} />
        </SocialPanelSection>
      )}
    </>
  );
}
