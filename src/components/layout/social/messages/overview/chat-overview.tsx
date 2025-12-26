import { ChatMenu } from '@/components/layout/social/messages/overview/chat-menu.tsx';
import { SocialPanelSection } from '@/components/layout/social/social-panel-section.tsx';
import { ChatList } from '@/components/layout/social/messages/overview/chat-list.tsx';
import { useConversations } from '@/hooks/chat/use-conversations.ts';
import { useContext, useState } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { ChatNewList } from '@/components/layout/social/messages/overview/chat-new-list.tsx';
import { useFriends } from '@/hooks/friends/use-friends.ts';
import { toast } from 'sonner';
import { ChatBotCard } from '@/components/layout/social/messages/overview/chat-bot-card.tsx';

interface ChatOverviewProps {
  onOpenChat: (conversationId: string) => void;
}
export function ChatOverview({ onOpenChat }: ChatOverviewProps) {
  const { conversations, isLoading, isError } = useConversations();
  const { loggedInUser } = useContext(SecurityContext);
  const [activeTab, setActiveTab] = useState<'messages' | 'new'>('messages');
  const [searchQuery, setSearchQuery] = useState('');

  const {
    friends,
    isLoading: isLoadingFriends,
    isError: isErrorFriends,
  } = useFriends();

  if (isError) {
    toast.error('Failed to load conversations. Please try again later.');
  }

  if (isErrorFriends) {
    toast.error('Failed to load friends. Please try again later.');
  }

  const normalizedQuery = searchQuery.trim().toLowerCase();

  const filteredConversations = conversations?.filter(conversation => {
    if (normalizedQuery.length === 0) {
      return true;
    }
    const searchableNames = conversation.participants
      .filter(p => p.id !== loggedInUser?.id)
      .map(p => p.username)
      .filter(name => name && name.length > 0)
      .join(' ');
    return searchableNames.toLowerCase().includes(normalizedQuery);
  });

  const safeFriends = friends || [];
  const filteredFriends = safeFriends.filter(friend => {
    // Only apply filter if we are on the 'new' tab AND there is a query
    if (activeTab !== 'new' || normalizedQuery.length === 0) {
      return true;
    }
    return friend.username.toLowerCase().includes(normalizedQuery);
  });

  return (
    <>
      <ChatMenu
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        onSearch={(query: string) => setSearchQuery(query)}
      />

      {activeTab === 'messages' && (
        <div className="flex flex-col h-[calc(100%-64px)] gap-2">
          {' '}
          {/* adjust 64px for your ChatMenu height */}
          <ChatBotCard />
          <SocialPanelSection
            title="Messages"
            className="flex flex-col max-h-[50%] overflow-auto"
          >
            <ChatList
              conversations={filteredConversations?.filter(
                c => c.type === 'DIRECT'
              )}
              shouldShowSkeleton={isLoading || isError}
              loggedInUserId={loggedInUser?.id}
              onChatClick={onOpenChat}
            />
          </SocialPanelSection>
          <SocialPanelSection
            title="Group messages"
            className="flex flex-col max-h-[50%] overflow-auto"
          >
            <ChatList
              conversations={filteredConversations?.filter(
                c => c.type === 'GROUP'
              )}
              shouldShowSkeleton={isLoading || isError}
              loggedInUserId={loggedInUser?.id}
              onChatClick={onOpenChat}
            />
          </SocialPanelSection>
        </div>
      )}

      {activeTab === 'new' && (
        <SocialPanelSection title="New message">
          <ChatNewList
            friends={filteredFriends}
            shouldShowSkeleton={isLoadingFriends || isErrorFriends}
          />
        </SocialPanelSection>
      )}
    </>
  );
}
