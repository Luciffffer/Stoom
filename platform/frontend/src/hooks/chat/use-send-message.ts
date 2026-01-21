import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useCreateConversation } from '@/hooks/chat/use-conversations.ts';
import type { NewConversationDto } from '@/model/chat/conversation.ts';
import { toast } from 'sonner';
import { LayoutContext } from '@/context/layout/layout-context.tsx';

export function useSendMessage() {
  const { loggedInUser } = useContext(SecurityContext);
  const { openConversation } = useContext(LayoutContext);

  const { mutate: createConversation, isPending } = useCreateConversation();

  const handleSendMessage = (otherUserId: string) => {
    const currentUserId = loggedInUser?.id;
    if (!currentUserId) {
      return;
    }

    const newConversationData: NewConversationDto = {
      type: 'DIRECT',
      participantIds: [currentUserId, otherUserId],
    };

    createConversation(newConversationData, {
      onSuccess: newConversation => {
        openConversation(newConversation.id);
      },
      onError: error => {
        toast.error('Failed to start conversation. Please try again.');
        console.error('Error creating conversation:', error);
      },
    });
  };

  return {
    handleSendMessage,
    isPending,
  };
}

export function useSendAiMessage() {
  const { loggedInUser } = useContext(SecurityContext);
  const { openConversation } = useContext(LayoutContext);

  const { mutate: createConversation, isPending } = useCreateConversation();

  const handleSendAiBotMessage = () => {
    const currentUserId = loggedInUser?.id;
    if (!currentUserId) {
      return;
    }

    const newConversationData: NewConversationDto = {
      type: 'AIBOT',
      participantIds: [currentUserId],
    };

    createConversation(newConversationData, {
      onSuccess: newConversation => {
        console.log('created AI bot conversation:', newConversation);
        openConversation(newConversation.id);
      },
      onError: error => {
        toast.error('Failed to start conversation. Please try again.');
        console.error('Error creating conversation:', error);
      },
    });
  };

  return {
    handleSendAiBotMessage,
    isPending,
  };
}
