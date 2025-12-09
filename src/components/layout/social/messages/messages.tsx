import { ChatOverview } from '@/components/layout/social/messages/overview/chat-overview.tsx';
import { Chat } from '@/components/layout/social/messages/chat/chat.tsx';
import { useContext } from 'react';
import { LayoutContext } from '@/context/layout/layout-context.tsx';

export function Messages() {
  const { activeConversation, openConversation, closeConversation } =
    useContext(LayoutContext);
  function openChat(id: string) {
    openConversation(id);
  }

  if (activeConversation) {
    return (
      <Chat
        conversationId={activeConversation}
        onNavigateBack={() => {
          closeConversation();
        }}
      />
    );
  }
  return <ChatOverview onOpenChat={openChat} />;
}
