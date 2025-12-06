import { ChatMenu } from '@/components/layout/social/messages/overview/chat-menu.tsx';
import { SocialPanelSection } from '@/components/layout/social/social-panel-section.tsx';
import { ChatList } from '@/components/layout/social/messages/overview/chat-list.tsx';
import { useConversations } from '@/hooks/chat/use-conversations.ts';
import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';

interface ChatOverviewProps {
  onOpenChat: (conversationId: string) => void;
}
export function ChatOverview({ onOpenChat }: ChatOverviewProps) {
  const { conversations, isLoading, isError } = useConversations();
  const { loggedInUser } = useContext(SecurityContext);

  if (conversations === undefined || loggedInUser === undefined) {
    return null;
  }

  return (
    <>
      <ChatMenu />
      <SocialPanelSection title="Messages">
        <ChatList
          conversations={conversations}
          loggedInUserId={loggedInUser?.id}
          onChatClick={onOpenChat}
        />
      </SocialPanelSection>
    </>
  );
}
