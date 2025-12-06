import { ChatOverview } from '@/components/layout/social/messages/overview/chat-overview.tsx';
import { Chat } from '@/components/layout/social/messages/chat/chat.tsx';
import { useContext } from 'react';
import { LayoutContext } from '@/context/layout/layout-context.tsx';

export function Messages() {
  const { activeConversation, openConversation, closeConversation } =
    useContext(LayoutContext);
  function openChat(id: string) {
    console.log('openChat', id);
    openConversation(id);
  }

  if (activeConversation) {
    console.log('render chat with ID:', activeConversation);
    return (
      <Chat
        conversationId={activeConversation}
        onNavigateBack={() => {
          closeConversation();
        }}
      />
    );
  }

  console.log('render overview');
  return <ChatOverview onOpenChat={openChat} />;
}
